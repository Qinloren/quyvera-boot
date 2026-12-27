package com.zeeyeh.quyvera.model.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class EmailCodeRequestDto {
    @NotBlank @Email
    private String email;
    private String captchaToken;
}
