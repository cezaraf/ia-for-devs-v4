package com.cezar.dev.airquality.weather;

public class UpstreamUnavailableException extends RuntimeException {

    public UpstreamUnavailableException(Throwable cause) {
        super(cause);
    }

    public UpstreamUnavailableException(String message) {
        super(message);
    }
}
