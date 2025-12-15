# Smart Home Automation Simulator

A Java-based desktop application that simulates and controls a smart home environment with multiple rooms, intelligent devices, and automation rules.

## Project Overview

### What is a Smart Home Simulator?
A **smart home simulator** is a software application that models the behavior of real-world smart home devices (lights, thermostats, TVs, motion sensors, etc.) and allows users to control them from a central dashboard. It demonstrates how modern homes can automate everyday tasks—like turning on lights when motion is detected or reducing heating at night to save energy.

### What This System Does
This simulator includes:
- **Device Management**: Simulates realistic smart devices:
  - Lights (with power consumption tracking)
  - Smart TVs
  - Thermostats (temperature control)
  - Motion Sensors
  - Window Blinds
  - Refrigerators (always-on appliance)
  - Washing Machines
  - Wardrobes/Closets

- **Room Organization**: Devices are grouped into rooms (Living Room, Bedroom, Kitchen, Bathroom), just like a real home.

- **Automation Rules**: The system applies intelligent rules:
  - **Motion Detection**: Lights automatically turn on when motion is detected in a room.
  - **Night Mode**: After 10 PM, the system cools the thermostat to 18°C and turns off TVs for comfort.
  - **Energy Saving**: Deactivates non-essential devices (lights, TVs) while keeping critical ones running (refrigerator, thermostats).
  - **Sleep Mode**: Turns off all devices except motion sensors for nighttime monitoring.

- **Central Control**: A user-friendly GUI dashboard lets you:
  - Browse rooms in a gallery view
  - View devices as a list or gallery grid with emoji icons
  - Turn devices ON/OFF with a single click
  - Monitor device states and power consumption
  - Trigger automation rules and energy-saving modes
  - Add/remove devices dynamically

### Why We Built It
This project demonstrates key software engineering practices:
1. **Object-Oriented Programming (OOP)**:
   - Inheritance (SmartDevice base class, device types extend it)
   - Interfaces (Controllable, EnergyConsumer, Schedulable)
   - Polymorphism (rules apply to different device types)

2. **Design Patterns**:
   - **Model-View-Controller (MVC)**: Separation of device logic, home structure, and UI
   - **Rule Engine Pattern**: Extensible automation rules that execute independently
   - **Factory Pattern**: Dynamic device creation in the UI

3. **Real-World Simulation**:
   - Realistic device behavior (thermostat temperature, energy consumption)
   - Time-aware automation (night mode checks current time)
   - State management (ON/OFF, temperature, motion detection)

### Purpose
This project is designed as a **learning tool** to understand:
- How IoT/smart home systems work architecturally
- Central control and automation in distributed systems
- Building maintainable, extensible code for device-centric applications
- Creating intuitive UIs for complex systems (room galleries, device grids)

## Key Features

### 1) Smart Device Behaviors
All smart devices in the simulator implement core behaviors through the `SmartDevice` abstract class and interfaces:

- **turnOn() / turnOff()**: Methods to activate or deactivate devices. For example, lights turn on/off, thermostats start/stop heating/cooling.
- **getStatus()**: Returns the current state of the device (ON/OFF, plus device-specific details like temperature or brightness).
- **Device-specific attributes**: Each device type has unique properties:
  - **Lights**: Brightness level (0-100%)
  - **Thermostats**: Target temperature (in °C)
  - **Smart TVs**: Channel number and volume
  - **Motion Sensors**: Detection status (motion detected or not)
  - **Window Blinds**: Open/close state
  - **Refrigerators**: Always-on with power consumption tracking
  - **Washing Machines**: Cycle status (idle, running, finished)
  - **Wardrobes**: Storage status (open/closed)

### 2) Central Controller
The `CentralController` class acts as the brain of the system, coordinating all device operations:

- **List device statuses**: Displays the current state of all devices across all rooms, including power consumption and specific attributes.
- **Execute mass actions**: Perform bulk operations like "turn all lights on" or "turn off all TVs" with a single command.
- **Energy-saving mode**: Automatically deactivates non-essential devices (lights, TVs, washing machines) while keeping critical ones running (refrigerators, thermostats, motion sensors) to reduce energy usage.
- **Scheduled tasks**: Supports time-based automation, such as applying night mode after 10 PM or triggering energy saving during off-hours.

### 3) Automation Rules
This is a major part of the project, implemented through the `RuleEngine` and `AutomationRule` classes using IF-THEN logic:

- **IF-THEN logic**: Rules evaluate conditions and execute actions automatically. For example:
  - **IF motion detected THEN turn on hallway light**: When a motion sensor in a room detects movement, it triggers the rule to turn on the lights in that room.
- Rules are extensible and can be added dynamically. Current rules include:
  - Motion detection rules for lighting
  - Night mode rules for temperature and device control
  - Energy-saving rules for power management

## Implementation Highlights

### Abstract class SmartDevice
```java
public abstract class SmartDevice implements Controllable {
    private final String id;
    private final String name;
    private boolean on = false;

    protected SmartDevice(String name) {
        this.id = IdGenerator.nextId();
        this.name = name;
    }

    @Override
    public void turnOn() {
        this.on = true;
    }

    @Override
    public void turnOff() {
        this.on = false;
    }
}
```

### Polymorphism when calling turnOn()
```java
public void applyEnergySavingActions() {
    for (SmartDevice d : home.listAllDevices()) {
        String deviceType = d.getClass().getSimpleName();
        if (deviceType.equals("Light") || deviceType.equals("SmartTV") || 
            deviceType.equals("WashingMachine") || deviceType.equals("WindowBlinds") || 
            deviceType.equals("Wardrobe")) {
            d.turnOff();  // Polymorphic call: different devices respond differently
        }
    }
}
```

### Interface implementation
```java
public interface Controllable {
    void turnOn();
    void turnOff();
}
```
(Implemented by `SmartDevice` and extended by concrete classes like `Light`, `Thermostat`.)

### A custom exception
```java
public class DeviceNotFoundException extends Exception {
    public DeviceNotFoundException(String id) {
        super("Device not found: " + id);
    }
}
```

### Collections (ArrayList/HashMap) used to store devices
```java
public class Room {
    private final List<SmartDevice> devices = new ArrayList<>();

    public void addDevice(SmartDevice device) {
        devices.add(device);
    }

    public List<SmartDevice> getDevices() {
        return Collections.unmodifiableList(devices);
    }
}
```

## How to Run
- Open the project in VS Code (Java support recommended).
- Run the `SmartHomeApp` main class from the IDE, or compile and run with javac/java.

Simple compile & run (from project root):
```
javac -d out -sourcepath src/main/java src/main/java/com/example/smarthome/ui/SmartHomeApp.java
java -cp out com.example.smarthome.ui.SmartHomeApp
```

Project structure: packages under `com.example.smarthome` (model, home, controller, rules, exceptions, ui, util).

GUI (Swing) run:
- To run the desktop dashboard (Swing), compile all sources and run `SmartHomeGuiApp`:
```
javac -d out -sourcepath src/main/java $(Get-ChildItem -Recurse -Filter *.java -Path src\main\java | ForEach-Object { $_.FullName })
java -cp out com.example.smarthome.ui.SmartHomeGuiApp
```

Note: On Windows PowerShell you can run the `javac` / `java` commands above as-is. If you use an IDE (VS Code), run the `SmartHomeGuiApp` class from the Run view.
"# Smarthome" 
"# Smart-home" 
"# Smart-home" 
