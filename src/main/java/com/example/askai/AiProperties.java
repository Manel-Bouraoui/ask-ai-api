package com.example.askai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Settings under {@code ai.*} in application.yml. */
@Validated
@ConfigurationProperties(prefix = "ai")
public record AiProperties(
        @NotBlank String model,
        @Positive long maxTokens,
        @NotBlank String effort,
        @NotBlank String systemPrompt) {
}
