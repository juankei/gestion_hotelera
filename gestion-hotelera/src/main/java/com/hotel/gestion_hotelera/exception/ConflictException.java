package com.hotel.gestion_hotelera.exception;
// Excepción personalizada para indicar que se ha producido un conflicto
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
