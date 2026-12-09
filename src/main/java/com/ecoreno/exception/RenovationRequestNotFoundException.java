package com.ecoreno.exception;

public class RenovationRequestNotFoundException extends RuntimeException{
    public RenovationRequestNotFoundException(String message) {
        super(message);
    }
}
