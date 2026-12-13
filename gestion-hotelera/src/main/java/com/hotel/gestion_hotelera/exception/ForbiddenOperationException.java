package com.hotel.gestion_hotelera.exception;

// Excepción personalizada para indicar que se ha intentado realizar una operación prohibida
public class ForbiddenOperationException extends RuntimeException {
    public ForbiddenOperationException(String message) {
        super(message);
    }
}
