package com.example.smarthome.home;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.example.smarthome.model.SmartDevice;

public class Room {
    private final String name;
    private final List<SmartDevice> devices = new ArrayList<>();

    public Room(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addDevice(SmartDevice device) {
        devices.add(device);
    }

    public boolean removeDevice(SmartDevice device) {
        return devices.remove(device);
    }

    public List<SmartDevice> getDevices() {
        return Collections.unmodifiableList(devices);
    }
}
