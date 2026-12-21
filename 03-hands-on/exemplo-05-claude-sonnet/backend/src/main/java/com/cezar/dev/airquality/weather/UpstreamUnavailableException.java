package com.cezar.dev.airquality.weather;

public class UpstreamUnavailableException extends RuntimeException {
    public UpstreamUnavailableException(Throwable cause) {
        super("upstream unavailable", cause);
    }
}
