package com.example.smarthome.rules;

import com.example.smarthome.home.Home;
import com.example.smarthome.model.SmartDevice;
import com.example.smarthome.model.Thermostat;
import com.example.smarthome.util.TimeUtils;

public class NightModeEnergySavingRule implements AutomationRule {
    @Override
    public void apply(Home home) {
        if (TimeUtils.isNight()) {
            for (SmartDevice d : home.listAllDevices()) {
                if (d instanceof Thermostat) {
                    Thermostat t = (Thermostat) d;
                    t.setTemperatureCelsius(18.0);
                } else if (d.getClass().getSimpleName().equals("SmartTV")) {
                    d.turnOff();
                }
            }
        }
    }

    @Override
    public String getName() {
        return "NightModeEnergySaving";
    }
}
