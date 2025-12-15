package com.example.smarthome.rules;

import com.example.smarthome.home.Home;
import com.example.smarthome.home.Room;
import com.example.smarthome.model.Light;
import com.example.smarthome.model.MotionSensor;

public class MotionDetectedTurnOnLightRule implements AutomationRule {
    @Override
    public void apply(Home home) {
        for (Room r : home.getRooms()) {
            boolean motion = r.getDevices().stream()
                    .filter(d -> d instanceof MotionSensor)
                    .map(d -> (MotionSensor) d)
                    .anyMatch(MotionSensor::isMotionDetected);

            if (motion) {
                r.getDevices().stream()
                        .filter(d -> d instanceof Light)
                        .map(d -> (Light) d)
                        .forEach(Light::turnOn);
            }
        }
    }

    @Override
    public String getName() {
        return "MotionDetectedTurnOnLight";
    }
}
