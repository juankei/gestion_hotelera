package com.hotel.gestion_hotelera.controller.web;


import com.hotel.gestion_hotelera.dto.AdminUserForm;
import com.hotel.gestion_hotelera.exception.ConflictException;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.model.Role;
import com.hotel.gestion_hotelera.model.User;
import com.hotel.gestion_hotelera.services.HotelService;
import com.hotel.gestion_hotelera.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUserController {
    // Servicios necesarios para la gestión de usuarios y hoteles
    private final UserService userService;
    private final HotelService hotelService;

    // Constructor para inyectar los servicios necesarios
    public AdminUserController(UserService userService, HotelService hotelService) {
        this.userService = userService;
        this.hotelService = hotelService;
    }

    // LISTA DE USUARIOS
    @GetMapping
    public String list(Model model) {
        List<User> users = new ArrayList<>();
        // Obtener todos los usuarios
        users = userService.findAll();

        // 2. Ordenarlos de menor a mayor por su id 
        for (int i = 0; i < users.size() - 1; i++) {
            for (int j = 0; j < users.size() - 1 - i; j++) {
                User actual = users.get(j);
                User siguiente = users.get(j + 1);
                if (actual.getId() > siguiente.getId()) {
                    users.set(j, siguiente);
                    users.set(j + 1, actual);
                }
            }
        }

        model.addAttribute("users", users);
        return "admin/usuarios";
    }

    // CREAR USUARIO

    @GetMapping("/nuevo")
    public String newUser(Model model) {
        model.addAttribute("adminUserForm", new AdminUserForm());
        return "admin/usuario-form";
    }
    // CREAR USUARIO 
    @PostMapping
    public String create(@Valid @ModelAttribute("adminUserForm") AdminUserForm form,BindingResult result, Principal principal,RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                // Crear un nuevo usuario con los datos del formulario
                userService.createByAdmin(principal.getName(), form.getName(), form.getEmail(),
                        form.getPassword(), form.getRole());
                redirect.addFlashAttribute("success", "Cuenta creada correctamente");
                // Redirigir a la lista de usuarios después de crear la cuenta
                return "redirect:/admin/usuarios";
            } catch (ConflictException e) {
                result.rejectValue("email", "email.duplicate", e.getMessage());
            } catch (InvalidDataException e) {
                result.reject("user.invalid", e.getMessage());
            }
        }
        return "admin/usuario-form";
    }

    // ACTIVAR Y DESACTIVAR USUARIO

    @PostMapping("/{id}/desactivar")
    public String deactivate(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        try {
            userService.setActive(principal.getName(), id, false);
            redirect.addFlashAttribute("success", "Cuenta desactivada");
        } catch (ConflictException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
    // ACTIVAR USUARIO
    @PostMapping("/{id}/activar")
    public String activate(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        // Activar el usuario con el ID proporcionado
        try {
            // Intentar activar el usuario
            userService.setActive(principal.getName(), id, true);
            redirect.addFlashAttribute("success", "Cuenta activada");
        } catch (ConflictException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    // ASIGNAR HOTELES A RECEPCIONISTAS

    @GetMapping("/{id}/hoteles")
    public String assignForm(@PathVariable int id, Principal principal,Model model, RedirectAttributes redirect) {
        User user;
        user = userService.getById(id);
        // Verificar que el usuario sea un recepcionista antes de asignarle hoteles
        if (user.getRole() != Role.RECEPCIONISTA) {
            redirect.addFlashAttribute("error", "Solo se pueden asignar hoteles a recepcionistas");
            return "redirect:/admin/usuarios";
        }
        // Obtener la lista de hoteles que el administrador puede gestionar
        model.addAttribute("user", user);
        // Agregar la lista de hoteles al modelo para que se pueda mostrar en la vista
        model.addAttribute("hotels", hotelService.findManageable(principal.getName()));
        // Retornar la vista para asignar hoteles al recepcionista
        return "admin/asignar-hoteles";
    }

    // PROCESAR ASIGNACIÓN DE HOTELES A RECEPCIONISTAS
    @PostMapping("/{id}/hoteles")
    public String assign(@PathVariable int id,@RequestParam(required = false) List<Integer> hotelIds,Principal principal, RedirectAttributes redirect) {
        // Inicializar la lista de hoteles a asignar
        List<Integer> hotelsToAssign = new ArrayList<>();
        // Verificar si se proporcionaron hoteles a asignar
        if (hotelIds != null) {
            hotelsToAssign = hotelIds;
        }
        // Intentar asignar los hoteles al recepcionista
        try {
            // Llamar al servicio para asignar los hoteles al recepcionista
            hotelService.assignHotels(principal.getName(), id, hotelsToAssign);
            // Agregar un mensaje de éxito indicando que las asignaciones se actualizaron correctamente
            redirect.addFlashAttribute("success", "Asignaciones actualizadas");
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}