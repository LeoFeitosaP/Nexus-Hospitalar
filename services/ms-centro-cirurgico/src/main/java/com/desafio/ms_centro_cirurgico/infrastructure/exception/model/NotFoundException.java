package com.desafio.ms_centro_cirurgico.infrastructure.exception.model;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
