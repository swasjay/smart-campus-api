package com.smartcampus.exception;

public class LinkedResourceNotFoundException extends RuntimeException {

    public LinkedResourceNotFoundException(String linkedId, String linkedType) {
        super("Cannot create sensor: the " + linkedType + " with id '"
                + linkedId + "' does not exist. "
                + "Please provide a valid roomId that exists in the system.");
    }
}