package itmo.is.util;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class Messages {
    private final MessageSource messageSource;

    public String getMessage(String code) {
        return messageSource.getMessage(code, null, code, Locale.getDefault());
    }

    public String getMessage(String code, Object[] args) {
        return messageSource.getMessage(code, args, code, Locale.getDefault());
    }
}
