package com.hotel.gestion_hotelera.controller.web;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class HomeController {
    
    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/login")
public String login() {
    return "login";
}

@GetMapping("/admin")
public String admin() {
    return "admin";
}
}
