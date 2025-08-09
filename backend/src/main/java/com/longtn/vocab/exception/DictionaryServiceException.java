package com.longtn.vocab.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class DictionaryServiceException extends RuntimeException {
    public DictionaryServiceException(String message) {
        super(message);
    }

    public DictionaryServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}