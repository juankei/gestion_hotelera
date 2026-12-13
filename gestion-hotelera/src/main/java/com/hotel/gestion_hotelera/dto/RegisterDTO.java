package com.hotel.gestion_hotelera.dto;
 
import jakarta.validation.constraints.*;
// DTO para el registro de un nuevo usuario
public class RegisterDTO {
    // Nombre del usuario
    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    // Correo electrónico del usuario   
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String email;

    // Contraseña del usuario
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    private String password;

    // Confirmación de la contraseña del usuario
    @NotBlank(message = "Debes confirmar la contraseña")
    private String confirmPassword;
    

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

    public String getConfirmPassword() {
        return confirmPassword;
    }
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}