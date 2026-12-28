package itmo.is.service;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.exception.ImportFileException;
import itmo.is.mapper.ImportOperationMapper;
import itmo.is.model.ImportOperation;
import itmo.is.model.ImportStatus;
import itmo.is.model.PersonDetails;
import itmo.is.model.Role;
import itmo.is.repository.ImportOperationRepository;
import itmo.is.util.Messages;
import itmo.is.util.SerializationRetry;
import itmo.is.util.SqlStates;
import itmo.is.websocket.UpdatesNotifier;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class ImportService {
    private static final Logger LOG = Logger.getLogger(ImportService.class.getName());

    private final JsonMapper jsonMapper;
    private final ImportAttemptService importAttemptService;
    private final ImportOperationRepository importOperationRepository;
    private final ImportHistory history;
    private final UpdatesNotifier updates;
    private final Validator validator;
    private final Messages messages;
    private final ImportOperationMapper importOperationMapper;

    public ImportOperationResponse importFile(MultipartFile file, PersonDetails user) {
        long id = history.begin(user, file.getOriginalFilename());
        try {
            byte[] bytes = read(file);
            List<OrganizationRequest> requests = parse(bytes);
            validate(requests);
            ImportOperationResponse response = SerializationRetry.run(() -> runAttempt(id, bytes, requests));
            // после решения о коммите narayana может завершать pg при восстановлении
            if (history.status(id) != ImportStatus.SUCCESS) {
                throw pending(id);
            }
            updates.refreshAll();
            return response;
        } catch (RuntimeException e) {
            history.finishFailed(id, e);
            throw e;
        } finally {
            history.release(id);
        }
    }

    private ImportOperationResponse runAttempt(long id, byte[] bytes, List<OrganizationRequest> requests) {
        var completion = new ImportAttemptService.Completion();
        try {
            return importAttemptService.importAttempt(id, bytes, requests, completion);
        } catch (RuntimeException e) {
            if (SqlStates.contains(e, SqlStates.SERIALIZATION_FAILURE) && !completion.rolledBack()) {
                LOG.log(Level.WARNING, "Импорт " + id + ": откат после 40001 не подтверждён", e);
                throw pending(id);
            }
            throw e;
        }
    }

    private ResponseStatusException pending(long id) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Импорт №" + id + " ещё завершается. Проверьте его статус в истории.");
    }

    @Transactional(readOnly = true)
    public List<ImportOperationResponse> findHistory(PersonDetails user) {
        List<ImportOperation> operations = user.getRole() == Role.ADMIN
                ? importOperationRepository.findAllByOrderByIdDesc()
                : importOperationRepository.findByPersonIdOrderByIdDesc(user.getId());
        return operations.stream().map(importOperationMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public String findFileKey(long id, PersonDetails user) {
        return importOperationRepository.findById(id)
                .filter(row -> user.getRole() == Role.ADMIN || row.getPerson().getId().equals(user.getId()))
                .filter(row -> row.getStatus() == ImportStatus.SUCCESS && row.getObjectKey() != null)
                .map(ImportOperation::getObjectKey)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Файл импорта не найден."));
    }

    private byte[] read(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException e) {
            throw fileError("import.error.invalid_json");
        }
    }

    private List<OrganizationRequest> parse(byte[] bytes) {
        List<OrganizationRequest> requests;
        try {
            requests = jsonMapper.readValue(bytes, new TypeReference<>() {});
        } catch (JacksonException e) {
            throw fileError("import.error.invalid_json");
        }
        if (requests == null) {
            throw fileError("import.error.invalid_json");
        }
        if (requests.isEmpty()) {
            throw fileError("import.error.empty_file");
        }
        return requests;
    }

    private void validate(List<OrganizationRequest> requests) {
        Map<String, String> errors = new LinkedHashMap<>();
        Set<String> fullNames = new HashSet<>();
        for (int i = 0; i < requests.size(); i++) {
            OrganizationRequest request = requests.get(i);
            if (request == null) {
                errors.put("Запись " + (i + 1), messages.getMessage("import.error.empty_record"));
                continue;
            }
            for (ConstraintViolation<OrganizationRequest> violation : validator.validate(request)) {
                errors.putIfAbsent(recordKey(i, violation.getPropertyPath().toString()), violation.getMessage());
            }
            checkNoIds(request, i, errors);
            if (request.fullName() != null && !fullNames.add(request.fullName())) {
                errors.put(recordKey(i, "fullName"), messages.getMessage("import.error.duplicate_full_name"));
            }
        }
        if (!errors.isEmpty()) {
            throw new ImportFileException(messages.getMessage("import.error.invalid_file"), errors);
        }
    }

    private void checkNoIds(OrganizationRequest request, int index, Map<String, String> errors) {
        if (request.coordinates() != null && request.coordinates().id() != null) {
            errors.put(recordKey(index, "coordinates.id"), messages.getMessage("import.error.id_not_allowed"));
        }
        checkNoIds(request.officialAddress(), "officialAddress", index, errors);
        checkNoIds(request.postalAddress(), "postalAddress", index, errors);
    }

    private void checkNoIds(AddressRequest address, String path, int index, Map<String, String> errors) {
        if (address == null) {
            return;
        }
        if (address.id() != null) {
            errors.put(recordKey(index, path + ".id"), messages.getMessage("import.error.id_not_allowed"));
        }
        if (address.town() != null && address.town().id() != null) {
            errors.put(recordKey(index, path + ".town.id"), messages.getMessage("import.error.id_not_allowed"));
        }
    }

    private String recordKey(int index, String field) {
        return "Запись " + (index + 1) + ": " + field;
    }

    private ImportFileException fileError(String code) {
        return new ImportFileException(messages.getMessage("import.error.invalid_file"),
                Map.of("file", messages.getMessage(code)));
    }


}
