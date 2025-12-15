package com.example.smarthome.model;

public class WindowBlinds extends SmartDevice {
    private double openPercentage = 100.0; // 0 = closed, 100 = open

    public WindowBlinds(String name) {
        super(name);
    }

    public double getOpenPercentage() {
        return openPercentage;
    }

    public void setOpenPercentage(double percentage) {
        this.openPercentage = Math.max(0, Math.min(100, percentage));
    }
}
