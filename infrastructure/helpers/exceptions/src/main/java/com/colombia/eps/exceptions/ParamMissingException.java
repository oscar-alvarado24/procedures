package com.colombia.eps.exceptions;

public class ParamMissingException extends RuntimeException {
    public ParamMissingException(String message) {
        super(message);
    }
}
