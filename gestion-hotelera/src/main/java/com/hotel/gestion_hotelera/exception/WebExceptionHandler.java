package com.hotel.gestion_hotelera.exception;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// Solo afecta a los controladores de las páginas web (HTML).
@ControllerAdvice(basePackages = "com.hotel.gestion_hotelera.controller.web")
public class WebExceptionHandler {
    // Manejador de excepciones para controladores web (HTML)
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException e, Model model,
                                 HttpServletResponse response) {
        return showError(404, e.getMessage(), model, response);
    }
    // Manejador de excepciones para operaciones prohibidas (403)
    @ExceptionHandler(ForbiddenOperationException.class)
    public String handleForbidden(ForbiddenOperationException e, Model model,
                                  HttpServletResponse response) {
        return showError(403, e.getMessage(), model, response);
    }
    // Manejador de excepciones para conflictos (409)
    @ExceptionHandler(ConflictException.class)
    public String handleConflict(ConflictException e, Model model,
                                 HttpServletResponse response) {
        return showError(409, e.getMessage(), model, response);
    }

    // Manejador de excepciones para datos inválidos (400)
    @ExceptionHandler(InvalidDataException.class)
    public String handleInvalidData(InvalidDataException e, Model model,
                                    HttpServletResponse response) {
        return showError(400, e.getMessage(), model, response);
    }
    // Método auxiliar para mostrar la página de error con el estado y mensaje correspondiente
    private String showError(int status, String message, Model model,
                             HttpServletResponse response) {
        response.setStatus(status);
        model.addAttribute("status", status);
        model.addAttribute("message", message);
        return "error/4xx";
    }
}