package com.hotel.gestion_hotelera.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import com.hotel.gestion_hotelera.model.Reservation;
import org.springframework.stereotype.Repository;

@Repository
public class ReservationRepository {
    // hash map para almacenar reservas por su ID
    private final Map<Integer, Reservation> reservations = new ConcurrentHashMap<>();
    // contador atómico para generar IDs únicos para las reservas nuevas
    private final AtomicInteger nextId = new AtomicInteger(1);

    // guarda una reserva en el repositorio, asignándole un ID si es nueva
    public Reservation save(Reservation r) {
        if (r.getId() == 0){
            r.setId(nextId.getAndIncrement());
        }
        reservations.put(r.getId(), r);
        return r;
    }

    // busca una reserva por su ID en el repositorio y la devuelve como Optional
    public Optional<Reservation> findById(int id) {
        for (Reservation r : reservations.values()) {
            if (r.getId() == id) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    // devuelve una lista con todas las reservas almacenadas en el repositorio
    public List<Reservation> findAll() {
        return new ArrayList<>(reservations.values());
    }

    // busca todas las reservas de un cliente por su ID y las devuelve como lista
    public List<Reservation> findByClientId(int clientId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getClient().getId() == clientId) {
                result.add(r);
            }
        }
        return result;
    }

    // busca todas las reservas de una habitación por su ID y las devuelve como lista
    public List<Reservation> findByRoomId(int roomId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.getRoom().getId() == roomId) {
                result.add(r);
            }
        }
        return result;
    }
}