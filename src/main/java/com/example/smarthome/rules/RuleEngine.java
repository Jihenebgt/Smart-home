package com.example.smarthome.rules;

import com.example.smarthome.home.Home;
import java.util.ArrayList;
import java.util.List;

public class RuleEngine {
    private final List<AutomationRule> rules = new ArrayList<>();

    public void addRule(AutomationRule r) {
        rules.add(r);
    }

    public void runAll(Home home) {
        for (AutomationRule r : rules) {
            r.apply(home);
        }
    }
}
