package com.example.smarthome.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.example.smarthome.controller.CentralController;
import com.example.smarthome.exceptions.DeviceNotFoundException;
import com.example.smarthome.home.Home;
import com.example.smarthome.home.Room;
import com.example.smarthome.model.EnergyConsumer;
import com.example.smarthome.model.Light;
import com.example.smarthome.model.MotionSensor;
import com.example.smarthome.model.Refrigerator;
import com.example.smarthome.model.SmartDevice;
import com.example.smarthome.model.SmartTV;
import com.example.smarthome.model.Thermostat;
import com.example.smarthome.model.Wardrobe;
import com.example.smarthome.model.WashingMachine;
import com.example.smarthome.model.WindowBlinds;
import com.example.smarthome.rules.MotionDetectedTurnOnLightRule;
import com.example.smarthome.rules.NightModeEnergySavingRule;
import com.example.smarthome.rules.RuleEngine;

public class SmartHomeGuiApp {
    private final Home home;
    private final CentralController controller;

    private JFrame frame;
    private JComboBox<String> roomCombo;
    private DefaultListModel<SmartDevice> deviceListModel;
    private JList<SmartDevice> deviceList;
    private JPanel deviceGallery;
    private JTextArea deviceDetails;
    private JTabbedPane tabs;

    public SmartHomeGuiApp() {
        home = new Home();
        setupSampleHome();
        controller = new CentralController(home);
        RuleEngine engine = new RuleEngine();
        engine.addRule(new MotionDetectedTurnOnLightRule());
        engine.addRule(new NightModeEnergySavingRule());
        controller.setRuleEngine(engine);
        // Start all devices in the order rooms were added (living, bedroom, kitchen, bathroom)
        startDevicesInOrder();
        initUI();
    }

    private void startDevicesInOrder() {
        // iterate rooms in their insertion order (as added in setupSampleHome)
        for (Room r : home.getRooms()) {
            for (SmartDevice d : r.getDevices()) {
                try {
                    d.turnOn();
                } catch (Exception ignored) {
                    // ignore device-level errors during startup; UI will still show current states
                }
            }
        }
    }

    private void setupSampleHome() {
        // LIVING ROOM
        Room living = new Room("Living Room");
        living.addDevice(new Light("Living Room Light"));
        living.addDevice(new SmartTV("Living Room TV"));
        living.addDevice(new MotionSensor("Living Room Motion"));
        living.addDevice(new WindowBlinds("Living Room Blinds"));
        living.addDevice(new Thermostat("Living Room Thermostat"));

        // BEDROOM
        Room bedroom = new Room("Bedroom");
        bedroom.addDevice(new Light("Bedroom Light"));
        bedroom.addDevice(new Thermostat("Bedroom Thermostat"));
        bedroom.addDevice(new MotionSensor("Bedroom Motion"));
        bedroom.addDevice(new Wardrobe("Bedroom Wardrobe"));
        bedroom.addDevice(new WindowBlinds("Bedroom Blinds"));

        // KITCHEN
        Room kitchen = new Room("Kitchen");
        kitchen.addDevice(new Light("Kitchen Light"));
        kitchen.addDevice(new Refrigerator("Kitchen Refrigerator"));
        kitchen.addDevice(new SmartTV("Kitchen TV"));
        kitchen.addDevice(new MotionSensor("Kitchen Motion"));
        kitchen.addDevice(new Thermostat("Kitchen Thermostat"));

        // BATHROOM
        Room bathroom = new Room("Bathroom");
        bathroom.addDevice(new Light("Bathroom Light"));
        bathroom.addDevice(new MotionSensor("Bathroom Motion"));
        bathroom.addDevice(new Thermostat("Bathroom Thermostat"));
        bathroom.addDevice(new WashingMachine("Washing Machine"));

        home.addRoom(living);
        home.addRoom(bedroom);
        home.addRoom(kitchen);
        home.addRoom(bathroom);
    }

    private void initUI() {
        frame = new JFrame("Smart Home Dashboard");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);

        JPanel topPanel = new JPanel(new BorderLayout());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));

        JButton runRulesBtn = new JButton("Automation");
        runRulesBtn.setToolTipText("Activates automation: motion turns lights on, night mode cools thermostat");
        runRulesBtn.addActionListener(this::onRunRules);
        
        JButton energySaveBtn = new JButton("Apply Energy Saving");
        energySaveBtn.addActionListener(this::onEnergySave);
        
        JButton sleepModeBtn = new JButton("Sleep Mode");
        sleepModeBtn.setToolTipText("Turns off all devices except motion sensors");
        sleepModeBtn.addActionListener(this::onSleepMode);

        JButton searchBtn = new JButton("Search by ID");
        searchBtn.setToolTipText("Search for a device by its ID across all rooms");
        searchBtn.addActionListener(e -> onSearchById());

        controls.add(runRulesBtn);
        controls.add(energySaveBtn);
        controls.add(sleepModeBtn);
        controls.add(searchBtn);
        topPanel.add(controls, BorderLayout.WEST);

        frame.add(topPanel, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout());

        // Left: rooms
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Rooms"));
        roomCombo = new JComboBox<>();
        for (Room r : home.getRooms()) roomCombo.addItem(r.getName());
        roomCombo.addActionListener(e -> refreshDevices());
        left.add(roomCombo, BorderLayout.NORTH);

        // Center: devices
        deviceListModel = new DefaultListModel<>();
        deviceList = new JList<>(deviceListModel);
        deviceList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deviceList.addListSelectionListener(e -> showDeviceDetails(deviceList.getSelectedValue()));

        // Device gallery (grid) plus list in a tabbed pane
        deviceGallery = new JPanel(new GridLayout(0, 2, 10, 10));
        JScrollPane galleryScroll = new JScrollPane(deviceGallery);
        tabs = new JTabbedPane();
        tabs.addTab("List", new JScrollPane(deviceList));
        tabs.addTab("Gallery", galleryScroll);
        left.add(tabs, BorderLayout.CENTER);

        main.add(left, BorderLayout.WEST);

        // Right: details and actions
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(BorderFactory.createTitledBorder("Device Details & Actions"));
        deviceDetails = new JTextArea();
        deviceDetails.setEditable(false);
        right.add(new JScrollPane(deviceDetails), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton onBtn = new JButton("Turn ON");
        onBtn.addActionListener(e -> toggleSelectedDevice(true));
        JButton offBtn = new JButton("Turn OFF");
        offBtn.addActionListener(e -> toggleSelectedDevice(false));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refreshDevices());
        JButton addDeviceBtn = new JButton("+ Add Device");
        addDeviceBtn.addActionListener(e -> onAddDevice());
        JButton removeDeviceBtn = new JButton("- Remove Device");
        removeDeviceBtn.setToolTipText("Remove the selected device from the current room");
        removeDeviceBtn.addActionListener(e -> onRemoveDevice());

        actions.add(onBtn);
        actions.add(offBtn);
        actions.add(refreshBtn);
        actions.add(addDeviceBtn);
        actions.add(removeDeviceBtn);

        right.add(actions, BorderLayout.SOUTH);

        main.add(right, BorderLayout.CENTER);

        // Create a center panel with CardLayout: gallery + main dashboard
        JPanel centerPanel = new JPanel(new CardLayout());

        // Gallery: grid of room tiles (colored panels with emoji as placeholder image)
        JPanel gallery = new JPanel();
        int cols = 2;
        int rows = Math.max(1, (home.getRooms().size() + cols - 1) / cols);
        gallery.setLayout(new GridLayout(rows, cols, 12, 12));
        gallery.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        Color[] palette = { new Color(0xFFCDD2), new Color(0xC8E6C9), new Color(0xBBDEFB), new Color(0xFFF9C4) };
        int pi = 0;
        for (Room r : home.getRooms()) {
            JPanel tile = new JPanel(new BorderLayout());
            tile.setBackground(palette[pi % palette.length]);
            pi++;
            JLabel emoji = new JLabel(getEmojiForRoom(r.getName()), SwingConstants.CENTER);
            emoji.setFont(new Font("Dialog", Font.PLAIN, 48));
            JLabel title = new JLabel(r.getName(), SwingConstants.CENTER);
            title.setFont(new Font("Dialog", Font.BOLD, 16));
            tile.add(emoji, BorderLayout.CENTER);
            tile.add(title, BorderLayout.SOUTH);
            tile.setPreferredSize(new Dimension(240, 160));
            tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tile.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    roomCombo.setSelectedItem(r.getName());
                    CardLayout cl = (CardLayout) centerPanel.getLayout();
                    cl.show(centerPanel, "main");
                }
            });
            gallery.add(tile);
        }

        centerPanel.add(new JScrollPane(gallery), "gallery");
        centerPanel.add(main, "main");

        frame.add(centerPanel, BorderLayout.CENTER);

        // Add a small toolbar button to go back to gallery
        JButton galleryBtn = new JButton("Gallery");
        galleryBtn.addActionListener(ae -> {
            CardLayout cl = (CardLayout) centerPanel.getLayout();
            cl.show(centerPanel, "gallery");
        });
        controls.add(galleryBtn);

        // Show gallery first
        CardLayout cl = (CardLayout) centerPanel.getLayout();
        cl.show(centerPanel, "gallery");

        if (roomCombo.getItemCount() > 0) roomCombo.setSelectedIndex(0);
        refreshDevices();
        frame.setVisible(true);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private String getEmojiForRoom(String name) {
        String n = name == null ? "" : name.toLowerCase();
        if (n.contains("living")) return "🛋️";
        if (n.contains("bed")) return "🛏️";
        if (n.contains("kitchen")) return "🍳";
        if (n.contains("bath")) return "🚿";
        return "🏠";
    }

    private String getEmojiForDevice(String deviceType) {
        if (deviceType == null) return "🔧";
        String t = deviceType.toLowerCase();
        if (t.contains("light")) return "💡";
        if (t.contains("tv")) return "📺";
        if (t.contains("thermostat")) return "🌡️";
        if (t.contains("motion")) return "👀";
        if (t.contains("refrigerator") || t.contains("fridge")) return "🧊";
        if (t.contains("washing")) return "🧺";
        if (t.contains("blinds")) return "🪟";
        if (t.contains("wardrobe") || t.contains("closet")) return "🧥";
        return "🔌";
    }

    private void onRunRules(ActionEvent e) {
        try {
            String msg = "🏠 LIKE A MAGIC ROBOT:\n\n"
                    + "When you clap your hands (motion sensor detects you),\n"
                    + "the robot automatically turns on all the lights in that room!\n\n"
                    + "At night (after 10 PM), the robot:\n"
                    + "  • Makes it cooler (sets thermostat to 18°C for comfy sleeping)\n"
                    + "  • Turns off the TV (so you can rest)\n\n"
                    + "This is what 'Run Rules' does - it's like telling your home\n"
                    + "to follow smart instructions without you touching anything!";
            showInfo("What Are Rules? (Explained for 5-Year-Olds!)", msg);
            controller.runRules();
            refreshDevices();
            showInfo("Rules Executed", "Rules executed successfully.\nYour home is now following the smart rules!");
        } catch (Exception ex) {
            showError("Rule Error", ex.getMessage());
        }
    }

    private void onEnergySave(ActionEvent e) {
        try {
            controller.applyEnergySavingActions();
            refreshDevices();
            showInfo("Energy Saved", "Energy-saving mode activated.\n"
                    + "Non-essential devices turned off:\n"
                    + "  • TVs\n"
                    + "  • Lights\n"
                    + "  • Washing Machines\n"
                    + "Essential devices remain on:\n"
                    + "  • Refrigerator\n"
                    + "  • Thermostats");
        } catch (Exception ex) {
            showError("Energy Save Error", ex.getMessage());
        }
    }

    private void onSleepMode(ActionEvent e) {
        try {
            // Turn off all devices except MotionSensor
            for (SmartDevice d : home.listAllDevices()) {
                if (!(d instanceof MotionSensor)) {
                    d.turnOff();
                }
            }
            refreshDevices();
            showInfo("Sleep Mode Activated", "All devices turned off except motion sensors.\nMotion sensors will keep watching for activity.");
        } catch (Exception ex) {
            showError("Sleep Mode Error", ex.getMessage());
        }
    }

    private void onAddDevice() {
        String roomName = (String) roomCombo.getSelectedItem();
        if (roomName == null) {
            showError("No Room", "Please select a room first.");
            return;
        }

        Room room = home.findRoomByName(roomName).orElse(null);
        if (room == null) return;

        String[] deviceTypes = {
            "Light", "SmartTV", "Thermostat", "MotionSensor", 
            "Wardrobe", "WindowBlinds", "Refrigerator", "WashingMachine"
        };

        String selected = (String) JOptionPane.showInputDialog(frame, 
            "Select device type to add:", "Add Device",
            JOptionPane.QUESTION_MESSAGE, null, deviceTypes, deviceTypes[0]);

        if (selected == null) return;

        String deviceName = JOptionPane.showInputDialog(frame, "Enter device name:", "New " + selected);
        if (deviceName == null || deviceName.trim().isEmpty()) {
            showError("Invalid Name", "Device name cannot be empty.");
            return;
        }

        try {
            SmartDevice newDevice = null;
            switch (selected) {
                case "Light": newDevice = new Light(deviceName); break;
                case "SmartTV": newDevice = new SmartTV(deviceName); break;
                case "Thermostat": newDevice = new Thermostat(deviceName); break;
                case "MotionSensor": newDevice = new MotionSensor(deviceName); break;
                case "Wardrobe": newDevice = new Wardrobe(deviceName); break;
                case "WindowBlinds": newDevice = new WindowBlinds(deviceName); break;
                case "Refrigerator": newDevice = new Refrigerator(deviceName); break;
                case "WashingMachine": newDevice = new WashingMachine(deviceName); break;
            }

            if (newDevice != null) {
                room.addDevice(newDevice);
                refreshDevices();
                showInfo("Device Added", "Device '" + deviceName + "' added to " + roomName);
            }
        } catch (Exception ex) {
            showError("Add Device Error", ex.getMessage());
        }
    }

    private void onRemoveDevice() {
        SmartDevice sel = deviceList.getSelectedValue();
        if (sel == null) {
            showError("No Selection", "Please select a device to remove.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(frame,
            "Remove device: " + sel.getName() + "?",
            "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            String roomName = (String) roomCombo.getSelectedItem();
            Room room = home.findRoomByName(roomName).orElse(null);
            if (room != null) {
                room.removeDevice(sel);
                refreshDevices();
                showInfo("Device Removed", "Device removed successfully.");
            }
        }
    }

    private void onSearchById() {
        String id = JOptionPane.showInputDialog(frame, "Enter Device ID:");
        if (id == null || id.trim().isEmpty()) return;

        SmartDevice device = home.findDeviceById(id.trim()).orElse(null);
        if (device == null) {
            showError("Device Not Found", "No device found with ID: " + id);
            return;
        }

        // Find the room and select it in combo
        for (Room r : home.getRooms()) {
            if (r.getDevices().contains(device)) {
                roomCombo.setSelectedItem(r.getName());
                break;
            }
        }

        // Switch to list tab
        tabs.setSelectedIndex(0);

        // Refresh devices to update the list
        refreshDevices();

        // Select the device in the list
        int index = deviceListModel.indexOf(device);
        if (index >= 0) {
            deviceList.setSelectedIndex(index);
            deviceList.ensureIndexIsVisible(index);
        }

        showDeviceDetails(device);
    }

    private void toggleSelectedDevice(boolean on) {
        SmartDevice sel = deviceList.getSelectedValue();
        if (sel == null) {
            showError("No Selection", "Please select a device first.");
            return;
        }
        try {
            if (on) controller.turnDeviceOn(sel.getId());
            else controller.turnDeviceOff(sel.getId());
            refreshDevices();
            showInfo("Success", "Device " + (on ? "turned ON" : "turned OFF") + ": " + sel.getName());
        } catch (DeviceNotFoundException ex) {
            showError("Device Not Found", ex.getMessage());
        } catch (Exception ex) {
            showError("Error", ex.getMessage());
        }
    }

    private void refreshDevices() {
        deviceListModel.clear();
        deviceGallery.removeAll();
        String roomName = (String) roomCombo.getSelectedItem();
        if (roomName == null) return;
        Room r = home.findRoomByName(roomName).orElse(null);
        if (r == null) return;
        List<SmartDevice> devices = r.getDevices();
        int idx = 0;
        for (SmartDevice d : devices) {
            deviceListModel.addElement(d);

            // device tile
            JPanel tile = new JPanel(new BorderLayout());
            tile.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            tile.setBackground(Color.WHITE);
            JLabel emoji = new JLabel(getEmojiForDevice(d.getClass().getSimpleName()), SwingConstants.CENTER);
            emoji.setFont(new Font("Dialog", Font.PLAIN, 36));
            JLabel title = new JLabel(d.getName(), SwingConstants.CENTER);
            title.setFont(new Font("Dialog", Font.PLAIN, 12));
            tile.add(emoji, BorderLayout.CENTER);
            tile.add(title, BorderLayout.SOUTH);
            tile.setPreferredSize(new Dimension(160, 110));
            int capturedIdx = idx;
            tile.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tile.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    deviceList.setSelectedValue(d, true);
                    showDeviceDetails(d);
                }
            });
            deviceGallery.add(tile);
            idx++;
        }
        deviceGallery.revalidate();
        deviceGallery.repaint();
    }

    private void showDeviceDetails(SmartDevice d) {
        if (d == null) {
            deviceDetails.setText("");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Type: ").append(d.getClass().getSimpleName()).append("\n");
        sb.append("ID: ").append(d.getId()).append("\n");
        sb.append("Name: ").append(d.getName()).append("\n");
        sb.append("Status: ").append(d.isOn() ? "ON" : "OFF").append("\n");
        sb.append("---\n");
        
        if (d instanceof EnergyConsumer) {
            sb.append("Power: ").append(((EnergyConsumer) d).getCurrentPowerUsageWatts()).append(" W\n");
        }
        if (d instanceof Thermostat) {
            sb.append("Temp: ").append(((Thermostat) d).getTemperatureCelsius()).append("°C\n");
        }
        if (d instanceof MotionSensor) {
            sb.append("Motion: ").append(((MotionSensor) d).isMotionDetected() ? "DETECTED" : "none").append("\n");
        }
        if (d instanceof WindowBlinds) {
            sb.append("Open: ").append(((WindowBlinds) d).getOpenPercentage()).append("%\n");
        }
        
        deviceDetails.setText(sb.toString());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SmartHomeGuiApp());
    }
}
