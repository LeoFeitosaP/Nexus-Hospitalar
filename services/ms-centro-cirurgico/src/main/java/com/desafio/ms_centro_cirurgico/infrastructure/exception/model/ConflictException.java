package com.desafio.ms_centro_cirurgico.infrastructure.exception.model;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
