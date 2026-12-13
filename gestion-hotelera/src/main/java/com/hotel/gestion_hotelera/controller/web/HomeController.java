package com.hotel.gestion_hotelera.controller.web;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class HomeController {
    // Página de inicio

    @GetMapping("/")
    public String home() {
        return "index";
    }
    // Página de login
    @GetMapping("/login")
    public String login() {
        return "login";
    }
    // Página de administración
    @GetMapping("/admin")
    public String admin() {
        return "redirect:/admin/usuarios";
    }
}
