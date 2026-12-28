package itmo.is.mapper;

import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.model.ImportOperation;
import org.springframework.stereotype.Component;

@Component
public class ImportOperationMapper {

    public ImportOperationResponse toResponse(ImportOperation operation) {
        return new ImportOperationResponse(operation.getId(), operation.getStatus(),
                operation.getPerson().getUsername(), operation.getAddedCount(),
                operation.getObjectKey() == null ? null : operation.getFileName());
    }
}
