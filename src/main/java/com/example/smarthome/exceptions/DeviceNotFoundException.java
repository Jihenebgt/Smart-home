package com.example.smarthome.exceptions;

public class DeviceNotFoundException extends Exception {
    public DeviceNotFoundException(String id) {
        super("Device not found: " + id);
    }
}
