package com.hotel.gestion_hotelera.dto;


import com.hotel.gestion_hotelera.model.Role;
import jakarta.validation.constraints.*;
// Formulario para la creación o edición de un usuario por un administrador
public class AdminUserForm {
    // Nombre del usuario
    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    // Correo electrónico del usuario
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    // Contraseña del usuario
    private String password;

    @NotNull(message = "Elige un rol")
    // Rol del usuario
    private Role role;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}