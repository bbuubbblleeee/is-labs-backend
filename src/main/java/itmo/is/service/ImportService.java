package itmo.is.service;

import itmo.is.dto.request.AddressRequest;
import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ImportFileException;
import itmo.is.mapper.ImportOperationMapper;
import itmo.is.model.ImportOperation;
import itmo.is.model.ImportStatus;
import itmo.is.model.PersonDetails;
import itmo.is.model.Role;
import itmo.is.repository.ImportOperationRepository;
import itmo.is.repository.PersonRepository;
import itmo.is.util.Messages;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ImportService {
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final OrganizationService organizationService;
    private final ImportOperationRepository importOperationRepository;
    private final PersonRepository personRepository;
    private final Validator validator;
    private final Messages messages;
    private final ImportOperationMapper importOperationMapper;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public ImportOperationResponse importFile(MultipartFile file, PersonDetails user) {
        List<OrganizationRequest> requests = parse(file);
        validate(requests);
        for (int i = 0; i < requests.size(); i++) {
            try {
                organizationService.save(requests.get(i));
            } catch (BadRequestException e) {
                throw new ImportFileException(messages.getMessage("import.error.invalid_file"),
                        Map.of(recordKey(i, e.getField()), e.getMessage()));
            }
        }
        ImportOperation operation = importOperationRepository.save(ImportOperation.builder()
                .status(ImportStatus.SUCCESS)
                .person(personRepository.getReferenceById(user.getId()))
                .addedCount(requests.size())
                .build());
        return importOperationMapper.toResponse(operation);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveFailed(PersonDetails user) {
        importOperationRepository.save(ImportOperation.builder()
                .status(ImportStatus.FAILED)
                .person(personRepository.getReferenceById(user.getId()))
                .build());
    }

    @Transactional(readOnly = true)
    public List<ImportOperationResponse> findHistory(PersonDetails user) {
        List<ImportOperation> operations = user.getRole() == Role.ADMIN
                ? importOperationRepository.findAllWithPerson()
                : importOperationRepository.findAllByPersonId(user.getId());
        List<ImportOperationResponse> response = new ArrayList<>();
        for (ImportOperation operation : operations) {
            response.add(importOperationMapper.toResponse(operation));
        }
        return response;
    }

    private List<OrganizationRequest> parse(MultipartFile file) {
        List<OrganizationRequest> requests;
        try (InputStream inputStream = file.getInputStream()) {
            requests = jsonMapper.readValue(inputStream, new TypeReference<>() {});
        } catch (IOException | JacksonException e) {
            requests = null;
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
