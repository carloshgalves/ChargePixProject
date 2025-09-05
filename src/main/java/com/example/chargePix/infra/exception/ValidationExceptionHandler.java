package com.example.chargePix.infra.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.validation.FieldError;

import java.util.List;

@RestControllerAdvice
public class ValidationExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<List<FieldErrorDTO>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
    List<FieldErrorDTO> errors = ex.getFieldErrors()
            .stream()
            .map(FieldErrorDTO::new)
            .toList();
    return ResponseEntity.badRequest().body(errors);
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<String> handleValidationException(ValidationException ex) {
    return ResponseEntity.badRequest().body(ex.getMessage());
  }

  // DTO for sending detailed errors
  public record FieldErrorDTO(String field, String message) {
    public FieldErrorDTO(FieldError error) {
      this(error.getField(), error.getDefaultMessage());
    }
  }
}
