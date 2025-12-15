package com.example.smarthome.rules;

import com.example.smarthome.home.Home;

public interface AutomationRule {
    void apply(Home home);
    String getName();
}
