package com.hotel.gestion_hotelera.services;


import com.hotel.gestion_hotelera.dto.HotelForm;
import com.hotel.gestion_hotelera.exception.*;
import com.hotel.gestion_hotelera.model.*;
import com.hotel.gestion_hotelera.repository.HotelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashSet;

@Service
public class HotelService {
    // Repositorio de hoteles y servicio de usuarios
    private final HotelRepository hotelRepository;
    // Servicio de usuarios
    private final UserService userService;

    // constructor del servicio de hoteles
    public HotelService(HotelRepository hotelRepository, UserService userService) {
        this.hotelRepository = hotelRepository;
        this.userService = userService;
    }
    // Obtiene un hotel por su ID, lanza excepción si no existe
    public Hotel getById(int id) {
        for (Hotel h : hotelRepository.findAll()) {
            if (h.getId() == id) {
                return h;
            }
        }
        throw new ResourceNotFoundException("Hotel no encontrado");
    }

    // Hoteles que el usuario puede gestionar
    public List<Hotel> findManageable(String email) {
        User actor;
        
        actor = userService.getByEmail(email);
        // Si el actor es administrador, puede gestionar todos los hoteles
        if (actor.getRole() == Role.ADMIN) {
            return hotelRepository.findAll();
        }
        // Si el actor es recepcionista, puede gestionar solo los hoteles asignados
        if (actor.getRole() == Role.RECEPCIONISTA) {
            List<Hotel> result = new ArrayList<>();
            // Recorrer todos los hoteles y añadir solo los asignados al recepcionista
            for (Hotel h : hotelRepository.findAll()) {
                if (actor.getAssignedHotelIds().contains(h.getId())) {
                    result.add(h);
                }
            }
            return result;
        }
        throw new ForbiddenOperationException("No tienes permiso para gestionar hoteles");
    }

    // Comprueba si el usuario puede gestionar un hotel específico, lanza excepción si no puede
    public void checkCanManage(String email, int hotelId) {
        User actor;
        actor = userService.getByEmail(email);
        // Si el actor es administrador, puede gestionar cualquier hotel
        if (actor.getRole() == Role.ADMIN) return;
        // Si el actor es recepcionista y tiene asignado el hotel, puede gestionarlo
        if (actor.getRole() == Role.RECEPCIONISTA && actor.getAssignedHotelIds().contains(hotelId)) return;
    
        throw new ForbiddenOperationException("No tienes permiso sobre este hotel");
    }

    // Crea un nuevo hotel, solo accesible para administradores
    public Hotel create(String email, HotelForm form) {
        Hotel hotel;
        // Verificar que el usuario es administrador
        requireAdmin(email);
        // Crear el nuevo hotel con los datos del formulario
        hotel = new Hotel(0, form.getName().trim(), form.getLocation().trim(), form.getCategory());
        return hotelRepository.save(hotel);
    }
    // Actualiza un hotel existente, accesible para administradores y recepcionistas asignados
    public Hotel update(String email, int hotelId, HotelForm form) {
        Hotel hotel;
        // Verificar que el usuario puede gestionar este hotel
        checkCanManage(email, hotelId);
        // Obtener el hotel a actualizar
        hotel = getById(hotelId);
        hotel.setName(form.getName().trim());
        hotel.setLocation(form.getLocation().trim());
        hotel.setCategory(form.getCategory());
        return hotelRepository.save(hotel);
    }
    // Verifica que el usuario es administrador, lanza excepción si no lo es
    private void requireAdmin(String email) {
        if (userService.getByEmail(email).getRole() != Role.ADMIN) {
            throw new ForbiddenOperationException("Solo un administrador puede hacer esto");
        }
    }

    // Asigna hoteles a un usuario, solo accesible para administradores
    public void assignHotels(String adminEmail, int userId, List<Integer> hotelIds) {
    requireAdmin(adminEmail);
    Set<Integer> ids = new HashSet<>();
    for (int hotelId : hotelIds) {
        getById(hotelId);          // lanza 404 si el hotel no existe
        ids.add(hotelId);
    }
    userService.setAssignedHotels(userId, ids);
}
}