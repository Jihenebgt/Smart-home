package com.example.smarthome.model;

public class Refrigerator extends SmartDevice implements EnergyConsumer {
    private double watts = 150.0;

    public Refrigerator(String name) {
        super(name);
        this.turnOn(); // Refrigerator is typically always on
    }

    @Override
    public double getCurrentPowerUsageWatts() {
        return isOn() ? watts : 0.0;
    }

    @Override
    public void setPowerUsageWatts(double watts) {
        this.watts = watts;
    }
}
