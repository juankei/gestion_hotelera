package com.hotel.gestion_hotelera.dto;


import jakarta.validation.constraints.NotBlank;
// DTO para el cambio de contraseña del usuario
public class ChangePasswordDTO {
    // Contraseña actual del usuario
    @NotBlank(message = "Introduce tu contraseña actual")
    private String currentPassword;

    // Nueva contraseña del usuario
    @NotBlank(message = "Introduce la nueva contraseña")
    private String newPassword;

    // Confirmación de la nueva contraseña
    @NotBlank(message = "Confirma la nueva contraseña")
    private String confirmPassword;

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
