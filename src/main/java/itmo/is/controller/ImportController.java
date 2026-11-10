package itmo.is.controller;

import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.model.PersonDetails;
import itmo.is.service.ImportService;
import itmo.is.util.SerializationRetry;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;

    @PostMapping
    public ImportOperationResponse importFile(@RequestParam("file") MultipartFile file,
                                              @AuthenticationPrincipal PersonDetails user) {
        try {
            return SerializationRetry.run(() -> importService.importFile(file, user));
        } catch (RuntimeException e) {
            // Транзакция импорта к этому моменту уже откатилась,
            // поэтому FAILED сохраняется отдельной транзакцией
            importService.saveFailed(user);
            throw e;
        }
    }

    @GetMapping
    public List<ImportOperationResponse> findHistory(@AuthenticationPrincipal PersonDetails user) {
        return importService.findHistory(user);
    }
}
