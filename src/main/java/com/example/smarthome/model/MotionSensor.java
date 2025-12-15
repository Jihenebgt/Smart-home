package com.example.smarthome.model;

public class MotionSensor extends SmartDevice {
    private boolean motionDetected = false;

    public MotionSensor(String name) {
        super(name);
    }

    public boolean isMotionDetected() {
        return motionDetected;
    }

    public void setMotionDetected(boolean motionDetected) {
        this.motionDetected = motionDetected;
    }
}
