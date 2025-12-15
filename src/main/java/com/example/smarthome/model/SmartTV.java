package com.example.smarthome.model;

public class SmartTV extends SmartDevice implements EnergyConsumer {
    private double watts = 80.0;

    public SmartTV(String name) {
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
