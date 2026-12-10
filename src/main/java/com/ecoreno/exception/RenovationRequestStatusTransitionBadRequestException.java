package com.ecoreno.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class RenovationRequestStatusTransitionBadRequestException extends RuntimeException{
    public RenovationRequestStatusTransitionBadRequestException(String message) {
        super(message);
    }
}
