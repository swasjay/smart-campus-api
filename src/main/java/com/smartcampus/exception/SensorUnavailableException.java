package com.smartcampus.exception;

public class SensorUnavailableException extends RuntimeException {

    public SensorUnavailableException(String sensorId, String status) {
        super("Sensor " + sensorId + " cannot accept new readings. "
                + "Its current status is " + status + ". "
                + "Only sensors with status ACTIVE can receive readings.");
    }
}