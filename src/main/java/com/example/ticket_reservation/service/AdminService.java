package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.*;
import com.example.ticket_reservation.model.*;
import com.example.ticket_reservation.repository.*;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;

    public AdminService(
            UserRepository userRepository,
            EventRepository eventRepository,
            ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getUsername(),
                        user.getFullName(),
                        user.getRole().name()))
                .toList();
    }

    public StatsResponse getStats() {
        List<Reservation> confirmed =
                reservationRepository.findByStatus(
                        ReservationStatus.CONFIRMED);

        long ticketsSold = confirmed.stream()
                .mapToLong(Reservation::getSeats).sum();

        double revenue = confirmed.stream()
                .mapToDouble(Reservation::getTotalAmount).sum();

        return new StatsResponse(
                userRepository.count(),
                eventRepository.count(),
                ticketsSold,
                revenue
        );
    }
}