package com.smartcampus.store;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {

    private static final DataStore INSTANCE = new DataStore();
    public static DataStore getInstance() { return INSTANCE; }

    private DataStore() { seedData(); }

    private final Map<String, Room>   rooms   = new HashMap<>();

    private final Map<String, Sensor> sensors = new HashMap<>();

    private final Map<String, List<SensorReading>> readings = new HashMap<>();

    private void seedData() {

        Room r1 = new Room("1", "Library Quiet Study",  50);
        Room r2 = new Room("2", "Computer Science Lab", 30);
        Room r3 = new Room("3", "Main Lecture Hall",   200);
        rooms.put("1", r1);
        rooms.put("2", r2);
        rooms.put("3", r3);

        addSensor(new Sensor("1", "Temperature", "ACTIVE",      22.5, "1"));
        addSensor(new Sensor("2", "CO2",         "ACTIVE",     412.0, "1"));
        addSensor(new Sensor("3", "Occupancy",   "ACTIVE",      18.0, "1"));
        addSensor(new Sensor("4", "Temperature", "MAINTENANCE",  0.0, "2"));
        addSensor(new Sensor("5", "Lighting",    "ACTIVE",      80.0, "2"));
        addSensor(new Sensor("6", "Occupancy",   "OFFLINE",      0.0, "3"));
    }

    private void addSensor(Sensor s) {
        sensors.put(s.getId(), s);
        readings.put(s.getId(), new ArrayList<>());
        Room room = rooms.get(s.getRoomId());
        if (room != null) {
            room.getSensorIds().add(s.getId());
        }
    }

    public Map<String, Room> getRooms()        { return rooms; }
    public Room   getRoom(String id)           { return rooms.get(id); }
    public void   putRoom(String id, Room r)   { rooms.put(id, r); }
    public void   deleteRoom(String id)        { rooms.remove(id); }

    public Map<String, Sensor> getSensors()    { return sensors; }
    public Sensor getSensor(String id)         { return sensors.get(id); }

    public void putSensor(Sensor s) {
        sensors.put(s.getId(), s);
        readings.put(s.getId(), new ArrayList<>());
        Room room = rooms.get(s.getRoomId());
        if (room != null) {
            room.getSensorIds().add(s.getId());
        }
    }

    public List<SensorReading> getReadings(String sensorId) {
        return readings.computeIfAbsent(sensorId, k -> new ArrayList<>());
    }

    public void addReading(String sensorId, SensorReading r) {
        getReadings(sensorId).add(r);
    }
}