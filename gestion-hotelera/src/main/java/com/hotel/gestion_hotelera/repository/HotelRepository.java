package com.hotel.gestion_hotelera.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import com.hotel.gestion_hotelera.model.Hotel;
import org.springframework.stereotype.Repository;

@Repository
public class HotelRepository {
    // hash map para almacenar hoteles por su ID
    private final Map<Integer, Hotel> hotels = new ConcurrentHashMap<>();
    // contador atómico para generar IDs únicos para los hoteles nuevos
    private final AtomicInteger nextId = new AtomicInteger(1);

    // guarda un hotel en el repositorio, asignándole un ID si es nuevo
    public Hotel save(Hotel hotel) {
        // si el hotel no tiene ID asignado, se le asigna uno nuevo
        if (hotel.getId() == 0){
            hotel.setId(nextId.getAndIncrement());
        }
        // se guarda o actualiza el hotel en el mapa por su ID
        hotels.put(hotel.getId(), hotel);
        // se devuelve el hotel guardado o actualizado
        return hotel;
    }

    // busca un hotel por su ID en el repositorio y lo devuelve como Optional
    public Optional<Hotel> findById(int id) {
        for (Hotel h : hotels.values()) {
            if (h.getId() == id) {
                return Optional.of(h);
            }
        }
        return Optional.empty();
    }

    // devuelve una lista con todos los hoteles almacenados en el repositorio
    public List<Hotel> findAll() {
        return new ArrayList<>(hotels.values());
    }
}