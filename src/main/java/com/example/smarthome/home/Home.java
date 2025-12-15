package com.example.smarthome.home;

import com.example.smarthome.model.SmartDevice;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Home {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public Optional<SmartDevice> findDeviceById(String id) {
        return rooms.stream()
                .flatMap(r -> r.getDevices().stream())
                .filter(d -> d.getId().equals(id))
                .findFirst();
    }

    public List<SmartDevice> listAllDevices() {
        List<SmartDevice> all = new ArrayList<>();
        rooms.forEach(r -> all.addAll(r.getDevices()));
        return all;
    }

    public Optional<Room> findRoomByName(String name) {
        return rooms.stream().filter(r -> r.getName().equalsIgnoreCase(name)).findFirst();
    }
}
