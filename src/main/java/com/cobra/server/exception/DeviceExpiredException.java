package com.cobra.server.exception;

public class DeviceExpiredException extends RuntimeException {

    public DeviceExpiredException(String message) {
        super(message);
    }
}
