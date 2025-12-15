package com.example.smarthome.model;

import com.example.smarthome.util.IdGenerator;

public abstract class SmartDevice implements Controllable {
    private final String id;
    private final String name;
    private boolean on = false;

    protected SmartDevice(String name) {
        this.id = IdGenerator.nextId();
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isOn() {
        return on;
    }

    @Override
    public void turnOn() {
        this.on = true;
    }

    @Override
    public void turnOff() {
        this.on = false;
    }

    @Override
    public String toString() {
        return String.format("%s[id=%s,name=%s,on=%s]", this.getClass().getSimpleName(), id, name, on);
    }
}
