package com.elearning.certificate_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class CertificateException extends RuntimeException {
    public CertificateException(String message) {
        super(message);
    }
}