package com.colombia.eps.exceptions;

public class CryptoException extends RuntimeException {
    public CryptoException(String message, Exception e) {
        super(message,e);
    }
}
