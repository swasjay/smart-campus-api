package com.smartcampus.exception;


public class ExceptionFactory {

    private ExceptionFactory() {}

    public static RoomNotEmptyException roomNotEmpty(String roomId, int count) {
        return new RoomNotEmptyException(roomId, count);
    }

    public static LinkedResourceNotFoundException linkedNotFound(
            String id, String type) {
        return new LinkedResourceNotFoundException(id, type);
    }

    public static SensorUnavailableException sensorUnavailable(
            String id, String status) {
        return new SensorUnavailableException(id, status);
    }
}