package com.example.smarthome.exceptions;

public class InvalidDeviceOperationException extends RuntimeException {
    public InvalidDeviceOperationException(String message) {
        super(message);
    }
}
