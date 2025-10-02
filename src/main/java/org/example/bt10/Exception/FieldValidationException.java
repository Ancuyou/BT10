package org.example.bt10.Exception;

import org.example.bt10.Models.FieldErrorDTO;

import java.util.List;

public class FieldValidationException extends RuntimeException{
    private final List<FieldErrorDTO> errors;
    public FieldValidationException(List<FieldErrorDTO> errors) {
        super("Validation failed");
        this.errors = errors;
    }
    public List<FieldErrorDTO> getErrors() {
        return errors;
    }
}
