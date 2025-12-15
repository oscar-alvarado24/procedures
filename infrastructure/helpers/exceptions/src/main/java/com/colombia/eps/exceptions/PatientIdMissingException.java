package com.colombia.eps.exceptions;

public class PatientIdMissingException extends RuntimeException {
    public PatientIdMissingException(String message) {
        super(message);
    }
}
