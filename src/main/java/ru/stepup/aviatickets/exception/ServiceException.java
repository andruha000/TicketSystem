package ru.stepup.aviatickets.exception;

public class ServiceException extends RuntimeException {
    public ServiceException(String message) {
        super(message);
    }
    public ServiceException(String message, Throwable cause) {
        this(message + ":" + cause.getMessage());
    }
}