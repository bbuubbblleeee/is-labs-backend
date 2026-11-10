package itmo.is.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegistrationRequest (
        @NotNull
        @NotBlank
        String username,

        @NotNull
        @NotBlank
        String password,

        @NotNull
        @NotBlank
        String repeatPassword
) {

    @AssertTrue(message = "{validation.repeat_password.invalid}")
    public boolean isRepeatPasswordValid() {
        return password.equals(repeatPassword);
    }

    public RegistrationRequest {
        username = username.trim();
    }
}
