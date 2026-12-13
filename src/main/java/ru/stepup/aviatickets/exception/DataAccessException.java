package ru.stepup.aviatickets.exception;

public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        this(message + ":" + cause.getMessage());
    }
}
