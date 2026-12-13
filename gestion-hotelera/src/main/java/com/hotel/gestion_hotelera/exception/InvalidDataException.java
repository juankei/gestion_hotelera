package com.hotel.gestion_hotelera.exception;
// Excepción personalizada para indicar que se han proporcionado datos inválidos
public class InvalidDataException extends RuntimeException {
    public InvalidDataException(String message) {
        super(message);
    }
}
