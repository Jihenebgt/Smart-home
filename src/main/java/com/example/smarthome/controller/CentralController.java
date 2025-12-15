package com.example.smarthome.controller;

import com.example.smarthome.home.Home;
import com.example.smarthome.model.SmartDevice;
import com.example.smarthome.rules.RuleEngine;
import com.example.smarthome.exceptions.DeviceNotFoundException;

import java.util.List;

public class CentralController {
    private final Home home;
    private RuleEngine ruleEngine;

    public CentralController(Home home) {
        this.home = home;
    }

    public void setRuleEngine(RuleEngine engine) {
        this.ruleEngine = engine;
    }

    public List<SmartDevice> listDevices() {
        return home.listAllDevices();
    }

    public void turnDeviceOn(String deviceId) throws DeviceNotFoundException {
        SmartDevice d = home.findDeviceById(deviceId).orElseThrow(() -> new DeviceNotFoundException(deviceId));
        d.turnOn();
    }

    public void turnDeviceOff(String deviceId) throws DeviceNotFoundException {
        SmartDevice d = home.findDeviceById(deviceId).orElseThrow(() -> new DeviceNotFoundException(deviceId));
        d.turnOff();
    }

    public void applyEnergySavingActions() {
        // Turn off non-essential devices, keep only necessary ones running
        String deviceType;
        for (SmartDevice d : home.listAllDevices()) {
            deviceType = d.getClass().getSimpleName();
            // Turn off: Lights, SmartTV, WashingMachine, WindowBlinds, Wardrobe
            if (deviceType.equals("Light") || deviceType.equals("SmartTV") || 
                deviceType.equals("WashingMachine") || deviceType.equals("WindowBlinds") || 
                deviceType.equals("Wardrobe")) {
                d.turnOff();
            }
            // Keep ON: Refrigerator, Thermostat (always needed for essential functions)
        }
    }

    public void runRules() {
        if (ruleEngine != null) {
            ruleEngine.runAll(home);
        }
    }
}
