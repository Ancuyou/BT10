package org.example.bt10.Exception;

import jakarta.validation.ConstraintViolationException;
import org.example.bt10.Models.FieldErrorDTO;
import org.example.bt10.Models.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // @ModelAttribute + @Valid mà không có BindingResult -> BindException
    @ExceptionHandler(BindException.class)
    public ResponseEntity<Response> handleBindException(BindException ex) {
        List<FieldErrorDTO> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(fe -> new FieldErrorDTO(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());

        return ResponseEntity.badRequest().body(new Response(false, "Validation failed", errors));
    }

    // @RequestBody validation
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Response> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<FieldErrorDTO> errors = ex.getBindingResult().getFieldErrors()
                .stream()
                .map(fe -> new FieldErrorDTO(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        return ResponseEntity.badRequest().body(new Response(false, "Validation failed", errors));
    }

    // validation groups / method parameter constraint violation
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Response> handleConstraintViolation(ConstraintViolationException ex) {
        List<FieldErrorDTO> errors = ex.getConstraintViolations()
                .stream()
                .map(cv -> {
                    String path = cv.getPropertyPath().toString(); // có thể là "addCategory.arg0.categoryName" ...
                    return new FieldErrorDTO(path, cv.getMessage());
                }).collect(Collectors.toList());
        return ResponseEntity.badRequest().body(new Response(false, "Validation failed", errors));
    }

    // Custom field validation (file checks)
    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<Response> handleFieldValidation(FieldValidationException ex) {
        return ResponseEntity.badRequest().body(new Response(false, "Validation failed", ex.getErrors()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Response> handleMaxSize(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .body(new Response(false, "File quá lớn", null));
    }

    // Catch-all
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Response> handleAll(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Response(false, "Internal server error: " + ex.getMessage(), null));
    }
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<Response> handleAuthException(AuthException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Response(false, ex.getMessage(), null));
    }
}
