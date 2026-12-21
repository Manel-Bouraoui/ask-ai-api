package com.example.askai;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuestionRequest(
        @NotBlank(message = "question must not be blank")
        @Size(max = 8000, message = "question must be at most 8000 characters")
        String question) {
}
