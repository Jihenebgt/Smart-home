package com.example.smarthome.ui;

import java.util.List;
import java.util.Scanner;

import com.example.smarthome.controller.CentralController;
import com.example.smarthome.exceptions.DeviceNotFoundException;
import com.example.smarthome.model.SmartDevice;

public class ConsoleMenu {
    private final CentralController controller;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(CentralController controller) {
        this.controller = controller;
    }

    public void start() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    listDevices();
                    break;
                case "2":
                    toggleDevice(true);
                    break;
                case "3":
                    toggleDevice(false);
                    break;
                case "4":
                    controller.runRules();
                    System.out.println("Rules executed.");
                    break;
                case "5":
                    controller.applyEnergySavingActions();
                    System.out.println("Applied energy-saving actions.");
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Unknown option");
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println("\n=== Smart Home Console ===");
        System.out.println("1) List devices");
        System.out.println("2) Turn device ON");
        System.out.println("3) Turn device OFF");
        System.out.println("4) Run automation rules");
        System.out.println("5) Apply energy saving actions");
        System.out.println("0) Exit");
        System.out.print("Choose: ");
    }

    private void listDevices() {
        List<SmartDevice> devices = controller.listDevices();
        if (devices.isEmpty()) {
            System.out.println("No devices.");
            return;
        }
        devices.forEach(d -> System.out.println(d));
    }

    private void toggleDevice(boolean on) {
        System.out.print("Enter device id: ");
        String id = scanner.nextLine().trim();
        try {
            if (on) controller.turnDeviceOn(id);
            else controller.turnDeviceOff(id);
            System.out.println("Done.");
        } catch (DeviceNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }
}
