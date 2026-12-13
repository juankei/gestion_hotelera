package com.hotel.gestion_hotelera.config;
import com.hotel.gestion_hotelera.model.*;
import com.hotel.gestion_hotelera.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,HotelRepository hotelRepository,RoomRepository roomRepository,PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Hoteles
        Hotel marAzul = hotelRepository.save(new Hotel(0, "Mar Azul", "Palma", 4));
        Hotel costaNorte = hotelRepository.save(new Hotel(0, "Costa Norte", "Alcúdia", 3));

        // Habitaciones
        roomRepository.save(new Room(0, marAzul.getId(), "101", "SENCILLA", 1,
                new BigDecimal("60.00"), "Vista interior"));
        roomRepository.save(new Room(0, marAzul.getId(), "102", "DOBLE", 2,
                new BigDecimal("90.00"), "Vista al mar"));
        roomRepository.save(new Room(0, marAzul.getId(), "204", "SUITE", 4,
                new BigDecimal("180.00"), "Suite familiar con terraza"));
        roomRepository.save(new Room(0, costaNorte.getId(), "204", "DOBLE", 2,
                new BigDecimal("80.00"), "Cerca de la playa"));

        // Usuarios
        userRepository.save(new User(0, "Admin", "admin@hotel.com",
                passwordEncoder.encode("Admin123!"), Role.ADMIN));

        User marta = new User(0, "Marta", "marta@hotel.com",
                passwordEncoder.encode("Recep123!"), Role.RECEPCIONISTA);
        marta.getAssignedHotelIds().add(marAzul.getId());   // solo Mar Azul
        userRepository.save(marta);

        userRepository.save(new User(0, "Carlos", "carlos@email.com",
                passwordEncoder.encode("Cliente123!"), Role.CLIENTE));

        User ana = new User(0, "Ana", "ana@email.com",
                passwordEncoder.encode("Cliente123!"), Role.CLIENTE);
        userRepository.save(ana);

        User baja = new User(0, "Cuenta Baja", "baja@email.com",
                passwordEncoder.encode("Baja123!"), Role.CLIENTE);
        baja.setActive(false);                               
        userRepository.save(baja);

  
    }
}
