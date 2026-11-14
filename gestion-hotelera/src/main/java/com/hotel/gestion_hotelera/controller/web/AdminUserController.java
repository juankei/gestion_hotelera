package com.hotel.gestion_hotelera.controller.web;


import com.hotel.gestion_hotelera.dto.AdminUserForm;
import com.hotel.gestion_hotelera.exception.ConflictException;
import com.hotel.gestion_hotelera.exception.InvalidDataException;
import com.hotel.gestion_hotelera.model.Hotel;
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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUserController {

    private final UserService userService;
    private final HotelService hotelService;

    public AdminUserController(UserService userService, HotelService hotelService) {
        this.userService = userService;
        this.hotelService = hotelService;
    }

    // LISTA DE USUARIOS
    @GetMapping
    public String list(Principal principal, Model model) {
        List<User> users;
        List<Hotel> hotels;
        Map<Integer, String> hotelNames;
        // Obtener todos los usuarios
        users = userService.findAll();

        //Ordenarlos de menor a mayor por su id 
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

        // Guardar el nombre de cada hotel usando su id como clave
        hotels = hotelService.findManageable(principal.getName());
        hotelNames = new HashMap<>();

        for (int i = 0; i < hotels.size(); i++) {
            Hotel hotel;
            hotel = hotels.get(i);
            hotelNames.put(hotel.getId(), hotel.getName());
        }

        model.addAttribute("users", users);
        model.addAttribute("hotelNames", hotelNames);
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
    public String create(@Valid @ModelAttribute("adminUserForm") AdminUserForm form,
                         BindingResult result, Principal principal,
                         RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                // Crear un nuevo usuario con los datos del formulario
                userService.createByAdmin(principal.getName(), form.getName(), form.getEmail(),
                        form.getPassword(), form.getRole());
                redirect.addFlashAttribute("success", "Cuenta creada correctamente");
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

    @PostMapping("/{id}/activar")
    public String activate(@PathVariable int id, Principal principal, RedirectAttributes redirect) {
        userService.setActive(principal.getName(), id, true);
        redirect.addFlashAttribute("success", "Cuenta activada");
        return "redirect:/admin/usuarios";
    }

    // ASIGNAR HOTELES A RECEPCIONISTAS

    @GetMapping("/{id}/hoteles")
    public String assignForm(@PathVariable int id, Principal principal,Model model, RedirectAttributes redirect) {
        User user;
        user = userService.getById(id);
        
        if (user.getRole() != Role.RECEPCIONISTA) {
            redirect.addFlashAttribute("error", "Solo se pueden asignar hoteles a recepcionistas");
            return "redirect:/admin/usuarios";
        }
        model.addAttribute("user", user);
        model.addAttribute("hotels", hotelService.findManageable(principal.getName()));
        return "admin/asignar-hoteles";
    }

    @PostMapping("/{id}/hoteles")
    public String assign(@PathVariable int id,@RequestParam(required = false) List<Integer> hotelIds,Principal principal, RedirectAttributes redirect) {

        List<Integer> hotelsToAssign = new ArrayList<>();
        
        if (hotelIds != null) {
            hotelsToAssign = hotelIds;
        }

        try {
            hotelService.assignHotels(principal.getName(), id, hotelsToAssign);
            redirect.addFlashAttribute("success", "Asignaciones actualizadas");
        } catch (InvalidDataException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/usuarios";
    }
}