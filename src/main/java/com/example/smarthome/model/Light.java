package com.example.smarthome.model;

public class Light extends SmartDevice implements EnergyConsumer {
    private double watts = 10.0;

    public Light(String name) {
        super(name);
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
