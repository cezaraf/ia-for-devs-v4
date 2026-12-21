package com.cezar.dev.airquality.weather;

public class UpstreamTimeoutException extends RuntimeException {
    public UpstreamTimeoutException(Throwable cause) {
        super("upstream timeout", cause);
    }
}
