package itmo.is.controller;

import itmo.is.dto.response.ImportOperationResponse;
import itmo.is.model.PersonDetails;
import itmo.is.service.ImportService;
import itmo.is.storage.ImportFileStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/imports")
public class ImportController {
    private final ImportService importService;
    private final ImportFileStorage storage;

    @PostMapping
    public ImportOperationResponse importFile(@RequestParam("file") MultipartFile file,
                                              @AuthenticationPrincipal PersonDetails user) {
        return importService.importFile(file, user);
    }

    @GetMapping
    public List<ImportOperationResponse> findHistory(@AuthenticationPrincipal PersonDetails user) {
        return importService.findHistory(user);
    }

    @GetMapping("/{id}/file")
    public ResponseEntity<byte[]> download(@PathVariable long id, @AuthenticationPrincipal PersonDetails user) {
        String key = importService.findFileKey(id, user);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .cacheControl(CacheControl.noStore())
                .body(storage.download(key));
    }
}
