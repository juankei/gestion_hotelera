package com.hotel.gestion_hotelera.services;
import com.hotel.gestion_hotelera.dto.RegisterDTO;
import com.hotel.gestion_hotelera.exception.*;
import com.hotel.gestion_hotelera.model.*;
import com.hotel.gestion_hotelera.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class UserService {
    // Servicio para la gestión de usuarios: registro, creación, cambio de contraseña, activación y consultas.
    private final UserRepository userRepository;
    // Inyección de dependencias: repositorio de usuarios y codificador de contraseñas.
    private final PasswordEncoder passwordEncoder;
    // Constructor para la inyección de dependencias.
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Registro público: siempre CLIENTE
    public User register(RegisterDTO dto) {
        // Validación de contraseñas: deben coincidir y no ser nulas.
        if (dto.getPassword() == null || !dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new InvalidDataException("Las contraseñas no coinciden");
        }

        return createUser(dto.getName(), dto.getEmail(), dto.getPassword(), Role.CLIENTE);
    }

    // Creación de usuario por parte del administrador: permite especificar el rol.
    public User createByAdmin(String actorEmail, String name, String email,
                            String password, Role role) {
        requireAdmin(actorEmail);
        if (role != Role.RECEPCIONISTA && role != Role.ADMIN) {
            throw new InvalidDataException("Solo se pueden crear cuentas de recepcionista o administrador");
        }
        return createUser(name, email, password, role);
    }



    // Se utiliza tanto para el registro público como para la creación por parte del administrador.
    private User createUser(String name, String email, String password, Role role) {
        String normalizedEmail;
        User user;
        // Validación de campos obligatorios: nombre, correo y contraseña.
        if (name == null || name.isBlank() || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw new InvalidDataException("Todos los campos son obligatorios");
        }
        // Validación de longitud de la contraseña.
        if (password.length() < 8) {
            throw new InvalidDataException("La contraseña debe tener al menos 8 caracteres");
        }
        // Normalización del correo electrónico: se eliminan espacios y se convierte a minúsculas.
        normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("Ya existe una cuenta con ese correo");
        }
        // Creación del objeto User y guardado en la base de datos.
        user = new User(0, name.trim(), normalizedEmail,
                passwordEncoder.encode(password), role);
        
        // devolución del usuario guardado en la base de datos.
        return userRepository.save(user);
    }

    // Cambio de contraseña para un usuario existente. Verifica la contraseña actual y valida la nueva contraseña.
    public void changePassword(String email, String currentPassword,
                               String newPassword, String confirmPassword) {
        User user;                        
        // Obtención del usuario por correo electrónico.
        user = getByEmail(email);
        // Verificación de la contraseña actual.
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new InvalidDataException("La contraseña actual no es correcta");
        }
        // Validación de la nueva contraseña.
        if (newPassword == null || newPassword.length() < 8) {
            throw new InvalidDataException("La nueva contraseña debe tener al menos 8 caracteres");
        }
        // Verificación de que la nueva contraseña coincida con la confirmación.
        if (!newPassword.equals(confirmPassword)) {
            throw new InvalidDataException("Las contraseñas no coinciden");
        }
        // Actualización de la contraseña del usuario y guardado en la base de datos.
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

        // Activación o desactivación de un usuario existente. Verifica que no se desactive al último administrador activo.
    public void setActive(String actorEmail, int userId, boolean active) {
        // Solo un administrador puede activar o desactivar cuentas
        requireAdmin(actorEmail);

        // Obtención del usuario por ID.
        User user = getById(userId);

        // Verificación de que no se desactive al último administrador activo.
        if (!active && user.getRole() == Role.ADMIN && user.isActive()) {
            // Contar el número de administradores activos.
            int activeAdmins = 0;
            for (User u : userRepository.findAll()) {
                if (u.getRole() == Role.ADMIN && u.isActive()) {
                    activeAdmins++;
                }
            }

            if (activeAdmins <= 1) {
                throw new ConflictException("No se puede desactivar al último administrador activo");
            }
        }
        user.setActive(active);
        userRepository.save(user);
    }
    // Obtención de un usuario por su ID. Lanza una excepción si no se encuentra.
    public User getById(int id) {
        for (User u : userRepository.findAll()) {
            if (u.getId() == id) {
                return u;
            }
        }
        throw new ResourceNotFoundException("Usuario no encontrado");
    }

    // Obtención de un usuario por su correo electrónico. Lanza una excepción si no se encuentra.
    public User getByEmail(String email) {
        for (User u : userRepository.findAll()) {
            if (u.getEmail().equals(email)) {
                return u;
            }
        }
        throw new ResourceNotFoundException("Usuario no encontrado");
    }
    // Obtención de todos los usuarios.
    public List<User> findAll() {
        return userRepository.findAll();
    }
    // Asignar hoteles a un recepcionista, verificando que el usuario tenga el rol adecuado.
    public void setAssignedHotels(int userId, Set<Integer> hotelIds) {
    User user = getById(userId);
    if (user.getRole() != Role.RECEPCIONISTA) {
        throw new InvalidDataException("Solo se pueden asignar hoteles a recepcionistas");
    }
    user.setAssignedHotelIds(new HashSet<>(hotelIds));
    userRepository.save(user);
   }
    // Verifica que el usuario sea administrador.
    public void requireAdmin(String email) {
    if (getByEmail(email).getRole() != Role.ADMIN) {
        throw new ForbiddenOperationException("Solo un administrador puede hacer esto");
    }
}
}