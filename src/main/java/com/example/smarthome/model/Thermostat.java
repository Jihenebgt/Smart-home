package com.example.smarthome.model;

public class Thermostat extends SmartDevice implements EnergyConsumer {
    private double currentCelsius = 21.0;
    private double watts = 100.0;

    public Thermostat(String name) {
        super(name);
    }

    public double getTemperatureCelsius() {
        return currentCelsius;
    }

    public void setTemperatureCelsius(double temp) {
        this.currentCelsius = temp;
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
