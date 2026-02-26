package com.desafio.ms_agendamento.infrastructure.exception.model;

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
