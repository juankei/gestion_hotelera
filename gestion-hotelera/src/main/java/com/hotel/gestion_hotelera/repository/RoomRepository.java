package com.hotel.gestion_hotelera.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;
import com.hotel.gestion_hotelera.model.Room;
import org.springframework.stereotype.Repository;

@Repository
public class RoomRepository {
    // hash map para almacenar habitaciones por su ID
    private final Map<Integer, Room> rooms = new ConcurrentHashMap<>();
    // contador atómico para generar IDs únicos para las habitaciones nuevas
    private final AtomicInteger nextId = new AtomicInteger(1);

    // guarda una habitación en el repositorio, asignándole un ID si es nueva
    public Room save(Room room) {
        // si la habitación no tiene ID asignado, se le asigna uno nuevo
        if (room.getId() == 0){
            room.setId(nextId.getAndIncrement());
        }
        // se guarda o actualiza la habitación en el mapa por su ID
        rooms.put(room.getId(), room);
        // se devuelve la habitación guardada o actualizada
        return room;
    }

    // busca una habitación por su ID en el repositorio y la devuelve como Optional
    public Optional<Room> findById(int id) {
        for (Room r : rooms.values()) {
            if (r.getId() == id) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    // devuelve una lista con todas las habitaciones almacenadas en el repositorio
    public List<Room> findAll() {
        return new ArrayList<>(rooms.values());
    }

    // busca todas las habitaciones de un hotel por su ID y las devuelve como lista
    public List<Room> findByHotelId(int hotelId) {
    
        List<Room> result = new ArrayList<>();
        for (Room r : rooms.values()) {
            if (r.getHotelId() == hotelId) {
                result.add(r);
            }
        }
        return result;
    }

    // el número solo puede repetirse en hoteles distintos
    public boolean existsByHotelIdAndNumber(int hotelId, String number) {

        for (Room r : rooms.values()) {
            if (r.getHotelId() == hotelId && r.getNumber().equals(number)) {
                return true;
            }
        }
        return false;
    }

    // elimina una habitación del repositorio por su ID
    public void deleteById(int id) {
        rooms.remove(id);
    }
    // verifica si existe una habitación con el mismo número en el mismo hotel, excluyendo una habitación específica por su ID
    public boolean existsByHotelIdAndNumberExcluding(int hotelId, String number, int excludedId) {
        for (Room r : rooms.values()) {
            if (r.getHotelId() == hotelId && r.getNumber().equals(number) && r.getId() != excludedId) {
                return true;
            }
        }
        return false;
}
}