package com.banking.exceptions;

public class UnacceptableCreditException extends RuntimeException {
    public UnacceptableCreditException(String message) {
        super(message);
    }
}
