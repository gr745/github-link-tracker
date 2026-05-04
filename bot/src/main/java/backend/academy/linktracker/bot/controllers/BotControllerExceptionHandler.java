package backend.academy.linktracker.bot.controllers;

import backend.academy.linktracker.bot.errors.ApiErrorResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = BotController.class)
public class BotControllerExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(BotControllerExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String description = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .map(msg -> "Validation failed: " + msg)
                .orElse("Validation failed");

        return respond(ex, description, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
        ConstraintViolationException.class,
        MethodArgumentTypeMismatchException.class,
        HttpMessageNotReadableException.class
    })
    public ResponseEntity<ApiErrorResponse> handleBadRequest(Exception ex) {
        return respond(ex, "Invalid request", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex) {
        return respond(ex, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ApiErrorResponse> respond(Exception ex, String description, HttpStatus status) {
        log(ex, description, status);

        ApiErrorResponse body = new ApiErrorResponse(
                description, String.valueOf(status.value()), ex.getClass().getSimpleName(), ex.getMessage(), List.of());

        return ResponseEntity.status(status).body(body);
    }

    private void log(Exception ex, String description, HttpStatus status) {
        var event = (status.is5xxServerError() ? LOGGER.atError() : LOGGER.atWarn())
                .addKeyValue("status", status.value())
                .addKeyValue("description", description)
                .addKeyValue("exception", ex.getClass().getSimpleName());

        if (status.is5xxServerError()) {
            event.setCause(ex).log("Bot error");
        } else {
            event.log("Scrapper error");
        }
    }
}
