package com.cezar.dev.airquality.weather;

public class InvalidWeatherRequestException extends RuntimeException {

	private final String detail;

	public InvalidWeatherRequestException(String detail) {
		super(detail);
		this.detail = detail;
	}

	public String getDetail() {
		return detail;
	}
}