package com.smartcampus.exception;

public class RoomNotEmptyException extends RuntimeException {

    public RoomNotEmptyException(String roomId, int count) {
        super("Room " + roomId + " cannot be deleted because it is currently "
                + "occupied by " + count + " active hardware sensor(s). "
                + "Remove all sensors from the room before deleting it.");
    }
}
