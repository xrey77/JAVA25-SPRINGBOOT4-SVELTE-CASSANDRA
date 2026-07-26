package com.springboot4.microservice.cassandra.exceptions;


import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

public class MfaVerificationException extends ResponseStatusException {

    public MfaVerificationException(String reason, HttpStatusCode status) {
        super(status, reason);
    }
}