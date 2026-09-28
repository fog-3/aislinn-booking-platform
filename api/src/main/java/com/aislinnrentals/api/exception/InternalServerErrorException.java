package com.aislinnrentals.api.exception;

public class InternalServerErrorException extends RuntimeException {
    public InternalServerErrorException(String message) { super(message); }
}
