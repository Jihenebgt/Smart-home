package com.example.smarthome.model;

public class WashingMachine extends SmartDevice implements EnergyConsumer {
    private double watts = 200.0;

    public WashingMachine(String name) {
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
