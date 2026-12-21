package com.example.askai;

import com.anthropic.errors.AnthropicIoException;
import com.anthropic.errors.AnthropicServiceException;
import com.anthropic.errors.RateLimitException;
import com.anthropic.errors.UnauthorizedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Maps failures to RFC 9457 problem responses. Upstream error details are logged, not leaked. */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalid(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(AnswerRefusedException.class)
    ProblemDetail refused(AnswerRefusedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    // Most specific first.
    @ExceptionHandler(RateLimitException.class)
    ProblemDetail rateLimited(RateLimitException e) {
        log.warn("AI provider rate limit hit after retries: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "The AI service is busy. Please try again shortly.");
    }

    @ExceptionHandler(UnauthorizedException.class)
    ProblemDetail unauthorized(UnauthorizedException e) {
        log.error("AI provider rejected credentials: {}", e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The AI service is misconfigured.");
    }

    @ExceptionHandler(AnthropicServiceException.class)
    ProblemDetail upstream(AnthropicServiceException e) {
        log.error("AI provider error {}: {}", e.statusCode(), e.getMessage());
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The AI service returned an error.");
    }

    @ExceptionHandler(AnthropicIoException.class)
    ProblemDetail io(AnthropicIoException e) {
        log.error("Could not reach AI provider", e);
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, "The AI service could not be reached.");
    }
}
