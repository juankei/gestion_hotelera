
package com.hotel.gestion_hotelera.config;

import org.springframework.security.config.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Configuración de seguridad para la aplicación web
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    // Configuración del filtro de seguridad
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/registro", "/catalogo", "/error",
                                "/habitaciones/**", "/css/**", "/js/**", "/images/**", "/csrf").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/hotels", "/api/hotels/**",
                                "/api/rooms", "/api/rooms/**").hasRole("ADMIN")

                        .requestMatchers("/csrf").permitAll()

                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")

                        .requestMatchers("/gestion", "/gestion/**")
                                .hasAnyRole("RECEPCIONISTA", "ADMIN")

                        .requestMatchers("/reservas", "/reservas/**").authenticated()

                        .requestMatchers("/api/**").authenticated()

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )

                .csrf(Customizer.withDefaults())

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                )

                .build();
    }
}
