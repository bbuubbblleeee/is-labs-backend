package itmo.is.controller;

import itmo.is.config.CacheLogging;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/cache/logging")
@RequiredArgsConstructor
public class CacheLoggingController {
    private final CacheLogging cacheLogging;

    @GetMapping
    public Settings get() {
        return new Settings(cacheLogging.isEnabled());
    }

    @PutMapping
    public Settings put(@RequestBody Settings settings) {
        cacheLogging.setEnabled(settings.enabled());
        return settings;
    }

    public record Settings(boolean enabled) {}
}
