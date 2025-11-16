package com.example.sdk;

public class WeatherSDKException extends RuntimeException {
    public WeatherSDKException(String message) {
        super(message);
    }
    public WeatherSDKException(String message, Throwable cause) {
        super(message, cause);
    }
}
