package com.hotel.gestion_hotelera.controller.web;


import com.hotel.gestion_hotelera.dto.ChangePasswordDTO;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class ProfileController {
    // Servicio de usuario inyectado
    private final UserService userService;
    // Constructor del controlador
    public ProfileController(UserService userService) {
        this.userService = userService;
    }
    // Muestra el perfil del usuario
    @GetMapping("/perfil")
    public String profile(Principal principal, Model model) {
        // Obtiene la información del usuario y la agrega al modelo
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        // Agrega un objeto ChangePasswordDTO al modelo para el formulario de cambio de contraseña
        model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
        return "perfil";
    }
    // Maneja la solicitud de cambio de contraseña del usuario
    @PostMapping("/perfil/password")
    // Valida el formulario de cambio de contraseña y maneja los errores
    public String changePassword(@Valid @ModelAttribute("changePasswordDTO") ChangePasswordDTO dto,BindingResult result,Principal principal, Model model,RedirectAttributes redirect) {

        // Si hay errores de validación, se mostrarán en el formulario
        if (!result.hasErrors()) {
            try {
                // Intenta cambiar la contraseña del usuario
                userService.changePassword(principal.getName(), dto.getCurrentPassword(),
                        dto.getNewPassword(), dto.getConfirmPassword());
                // Si la contraseña se cambia correctamente, se agrega un mensaje de éxito
                redirect.addFlashAttribute("success", "Contraseña actualizada correctamente");
                return "redirect:/perfil";
            } catch (InvalidDataException e) {
                result.reject("password.invalid", e.getMessage());
            }
        }
        // Si hay errores, se vuelve a mostrar el formulario con los mensajes de error
        model.addAttribute("user", userService.getByEmail(principal.getName()));
        return "perfil";
    }
}