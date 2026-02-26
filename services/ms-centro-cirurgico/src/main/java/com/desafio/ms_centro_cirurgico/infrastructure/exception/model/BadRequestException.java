package com.desafio.ms_centro_cirurgico.infrastructure.exception.model;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
