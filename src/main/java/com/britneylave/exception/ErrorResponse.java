package com.britneylave.exception;

import org.springframework.http.HttpStatus;

public record ErrorResponse (
        HttpStatus errorCode,
        String message
){}
