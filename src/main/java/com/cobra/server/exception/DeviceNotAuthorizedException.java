package com.cobra.server.exception;

public class DeviceNotAuthorizedException extends RuntimeException {

    public DeviceNotAuthorizedException(String message) {
        super(message);
    }
}
