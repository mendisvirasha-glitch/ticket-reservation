
package com.example.ticket_reservation.config;

import com.example.ticket_reservation.model.*;
import com.example.ticket_reservation.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadData(
            UserRepository userRepository,
            EventRepository eventRepository,
            PasswordEncoder passwordEncoder,
            MongoTemplate mongoTemplate) {

        return args -> {

            System.out.println("========== DATALOADER STARTED ==========");

            System.out.println("DATABASE: " +
                    mongoTemplate.getDb().getName());

            System.out.println("EXISTING USERS: " +
                    userRepository.count());

            System.out.println("EXISTING EVENTS: " +
                    eventRepository.count());

            createUser(userRepository, passwordEncoder,
                    "admin", "admin123", "System Administrator",
                    Role.ADMIN);

            createUser(userRepository, passwordEncoder,
                    "organizer", "organizer123", "Event Organizer",
                    Role.ORGANIZER);

            createUser(userRepository, passwordEncoder,
                    "customer", "customer123", "Test Customer",
                    Role.CUSTOMER);

            if (eventRepository.count() == 0) {

                Event event = Event.builder()
                        .name("University Music Festival")
                        .description("Live music and entertainment")
                        .venue("Colombo")
                        .eventDate(LocalDateTime.now().plusDays(30))
                        .totalSeats(20)
                        .availableSeats(20)
                        .ticketPrice(1000)
                        .organizer("organizer")
                        .build();

                eventRepository.save(event);

                System.out.println("Sample event created!");
            }

            System.out.println("FINAL USERS: " +
                    userRepository.count());

            System.out.println("FINAL EVENTS: " +
                    eventRepository.count());

            System.out.println("========== DATALOADER FINISHED ==========");
        };
    }

    private void createUser(
            UserRepository repository,
            PasswordEncoder encoder,
            String username,
            String password,
            String fullName,
            Role role) {

        if (!repository.existsByUsername(username)) {

            AppUser user = AppUser.builder()
                    .username(username)
                    .password(encoder.encode(password))
                    .fullName(fullName)
                    .role(role)
                    .build();

            repository.save(user);

            System.out.println("Created account: " + username);
        }
    }
}
