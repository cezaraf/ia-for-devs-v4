package com.cezar.dev.airquality.exceptions;

/**
 * Lançada quando a API de geocoding não encontra nenhuma cidade para o termo informado.
 */
public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String message) {
        super(message);
    }
}
