package com.example.smarthome.model;

public interface EnergyConsumer {
    double getCurrentPowerUsageWatts();
    void setPowerUsageWatts(double watts);
}
