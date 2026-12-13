package com.hotel.gestion_hotelera.services;
import com.hotel.gestion_hotelera.model.User;
import com.hotel.gestion_hotelera.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        String normalizedEmail;
        Optional<User> found;
        User user;
        String role;
        boolean isDisabled ;
        // Buscar al usuario (el registro guarda los correos en minúsculas)
        normalizedEmail = email.trim().toLowerCase();
        found = userRepository.findByEmail(normalizedEmail);

        // Si no existe, avisar a Spring Security
        if (found.isEmpty()) {
            throw new UsernameNotFoundException("Credenciales incorrectas");
        }
        user = found.get();

        // Preparar los datos que Spring necesita
        role = user.getRole().name();      
        isDisabled = !user.isActive();     

        // Devolver la ficha para que Spring compruebe la contraseña
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .roles(role)
                .disabled(isDisabled)
                .build();
    }
}