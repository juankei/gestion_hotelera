package com.hotel.gestion_hotelera.controller.web;

import com.hotel.gestion_hotelera.services.UserService;
import com.hotel.gestion_hotelera.dto.RegisterDTO;
import com.hotel.gestion_hotelera.exception.ConflictException;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    // Servicio de usuario para manejar el registro y la autenticación
    private final UserService userService;
    // Constructor
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    // Mostrar el formulario de registro
    @GetMapping("/registro")
    // Manejar el envío del formulario de registro
    public String showForm(Model model) {
        // Agregar un objeto RegisterDTO al modelo para que el formulario pueda enlazarse con él
        model.addAttribute("registerDTO", new RegisterDTO());
        return "registro";
    }
    // Manejar el envío del formulario de registro
    @PostMapping("/registro")
    // Validar los datos del formulario y manejar los errores de validación
    public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO dto,
                           BindingResult result) {
        if (result.hasErrors()) {
            return "registro";
        }
        // Intentar registrar al usuario y manejar posibles excepciones
        try {
            userService.register(dto);
        } catch (ConflictException e) {
            result.rejectValue("email", "email.duplicate", e.getMessage());
            return "registro";
        } catch (InvalidDataException e) {
            result.reject("register.invalid", e.getMessage());
            return "registro";
        }
        return "redirect:/login?registered";
    }
}