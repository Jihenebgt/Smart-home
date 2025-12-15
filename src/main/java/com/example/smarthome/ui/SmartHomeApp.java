package com.example.smarthome.ui;

import com.example.smarthome.controller.CentralController;
import com.example.smarthome.home.Home;
import com.example.smarthome.home.Room;
import com.example.smarthome.model.*;
import com.example.smarthome.rules.*;

public class SmartHomeApp {
    public static void main(String[] args) {
        Home home = new Home();

        Room living = new Room("Living Room");
        Light light1 = new Light("Living Light");
        SmartTV tv = new SmartTV("Living TV");
        MotionSensor ms = new MotionSensor("Living Motion");
        living.addDevice(light1);
        living.addDevice(tv);
        living.addDevice(ms);

        Room bedroom = new Room("Bedroom");
        Light light2 = new Light("Bedroom Light");
        Thermostat thermostat = new Thermostat("Bedroom Thermostat");
        bedroom.addDevice(light2);
        bedroom.addDevice(thermostat);

        home.addRoom(living);
        home.addRoom(bedroom);

        CentralController controller = new CentralController(home);

        RuleEngine engine = new RuleEngine();
        engine.addRule(new MotionDetectedTurnOnLightRule());
        engine.addRule(new NightModeEnergySavingRule());
        controller.setRuleEngine(engine);

        ConsoleMenu menu = new ConsoleMenu(controller);
        menu.start();
    }
}
