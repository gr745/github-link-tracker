package backend.academy.linktracker.scrapper.controllers;

import backend.academy.linktracker.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.errors.AlreadyExistedException;
import backend.academy.linktracker.scrapper.errors.BadRequestException;
import backend.academy.linktracker.scrapper.errors.UnexistedException;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse(ex.getMessage(), "400", ex.getObjectName(), ex.getMessage(), List.of()));
    }

    @ExceptionHandler(AlreadyExistedException.class)
    public ResponseEntity<ApiErrorResponse> handleAlreadyExistedExceptions(AlreadyExistedException ex) {

        return ResponseEntity.status(409)
                .body(new ApiErrorResponse(
                        ex.getMessage(), "409", "AlreadyExistedException", ex.getMessage(), List.of()));
    }

    @ExceptionHandler(UnexistedException.class)
    public ResponseEntity<ApiErrorResponse> handleUnexistedExceptions(UnexistedException ex) {
        return ResponseEntity.status(404)
                .body(new ApiErrorResponse(ex.getMessage(), "404", "UnexistedException", ex.getMessage(), List.of()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationBadExceptions(BadRequestException ex) {
        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse(ex.getMessage(), "400", ex.getMessage(), ex.getMessage(), List.of()));
    }
}
