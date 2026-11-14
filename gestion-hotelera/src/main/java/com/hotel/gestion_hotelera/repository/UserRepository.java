package com.hotel.gestion_hotelera.repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import com.hotel.gestion_hotelera.model.User;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {
    // hash map para almacenar usuarios por su ID
    private final Map<Integer, User> users = new ConcurrentHashMap<>();
    // contador atómico para generar IDs únicos para los usuarios nuevos
    private final AtomicInteger nextId = new AtomicInteger(1);

    // guarda un usuario en el repositorio, asignándole un ID si es nuevo
    public User save(User user) {
        // si el usuario no tiene ID asignado, se le asigna uno nuevo
        if (user.getId() == 0){
            user.setId(nextId.getAndIncrement());
        }
        // se guarda o actualiza el usuario en el mapa por su ID
        users.put(user.getId(), user);
        // se devuelve el usuario guardado o actualizado
        return user;
    }

    // busca un usuario por su ID en el repositorio y lo devuelve como Optional
    public Optional<User> findById(int id) {
        // se obtiene el usuario del mapa por su ID, si existe
        for (User u : users.values()) {
            if (u.getId() == id) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    // busca un usuario por su email en el repositorio y lo devuelve como Optional
    public Optional<User> findByEmail(String email) {
        // se filtran los usuarios por email ignorando mayúsculas y minúsculas
        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return Optional.of(u);
            }
        }
        return Optional.empty();
    }

    // verifica si existe un usuario con el email dado en el repositorio y devuelve true si existe, false en caso contrario
    public boolean existsByEmail(String email) {
        for (User u : users.values()) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return true;
            }
        }
        return false;
    }

    // devuelve una lista con todos los usuarios almacenados en el repositorio
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }
}
