package com.example.smarthome.model;

import java.time.LocalTime;

public interface Schedulable {
    void scheduleTurnOn(LocalTime time);
    void scheduleTurnOff(LocalTime time);
}
