package ru.kraser.job_parser.exception;

import lombok.Getter;

@Getter
public class AlreadyExistsException extends RuntimeException {

    private final String field;

    public AlreadyExistsException(String field, String message) {
        super(message);
        this.field = field;
    }
}
