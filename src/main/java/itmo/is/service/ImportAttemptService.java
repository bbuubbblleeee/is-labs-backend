package itmo.is.service;

import itmo.is.dto.request.OrganizationRequest;
import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.exception.BadRequestException;
import itmo.is.exception.ImportFileException;
import itmo.is.mapper.ImportOperationMapper;
import itmo.is.model.ImportOperation;
import itmo.is.repository.ImportOperationRepository;
import itmo.is.storage.ImportFileParticipant;
import itmo.is.util.Messages;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class ImportAttemptService {
    private static final Logger LOG = Logger.getLogger(ImportAttemptService.class.getName());

    @Value("${import.demo.pause-after-upload-ms:0}")
    private long pauseAfterUploadMs;
    @Value("${import.demo.fail-after-upload:false}")
    private boolean failAfterUpload;

    private final OrganizationService organizationService;
    private final ImportOperationRepository importOperationRepository;
    private final ImportFileParticipant fileParticipant;
    private final ImportOperationMapper importOperationMapper;
    private final Messages messages;

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public ImportOperationResponse importAttempt(long id, byte[] bytes, List<OrganizationRequest> requests,
                                                 Completion completion) {
        TransactionSynchronizationManager.registerSynchronization(completion);
        String key = fileParticipant.upload(bytes);
        afterUpload(id);
        for (int i = 0; i < requests.size(); i++) {
            try {
                organizationService.saveForImport(requests.get(i));
            } catch (BadRequestException e) {
                String field = "Запись " + (i + 1) + ": " + e.getField();
                throw new ImportFileException(messages.getMessage("import.error.invalid_file"),
                        Map.of(field, e.getMessage()));
            }
        }
        ImportOperation operation = importOperationRepository.findById(id).orElseThrow();
        operation.succeed(requests.size(), key);
        return importOperationMapper.toResponse(operation);
    }

    private void afterUpload(long id) {
        if (pauseAfterUploadMs > 0) {
            LOG.info("Импорт " + id + ": PUT завершён, пауза перед изменениями в PostgreSQL");
            try {
                Thread.sleep(pauseAfterUploadMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Демонстрация прервана", e);
            }
        }
        if (failAfterUpload) {
            throw new IllegalStateException("Демонстрационный отказ после PUT");
        }
    }

    static final class Completion implements TransactionSynchronization {
        private volatile boolean rolledBack;

        @Override
        public void afterCompletion(int status) {
            rolledBack = status == STATUS_ROLLED_BACK;
        }

        boolean rolledBack() {
            return rolledBack;
        }
    }
}
