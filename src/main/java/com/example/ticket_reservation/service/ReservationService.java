package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.*;
import com.example.ticket_reservation.model.*;
import com.example.ticket_reservation.repository.*;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final EventRepository eventRepository;
    private final EventService eventService;

    public ReservationService(
            ReservationRepository reservationRepository,
            EventRepository eventRepository,
            EventService eventService) {
        this.reservationRepository = reservationRepository;
        this.eventRepository = eventRepository;
        this.eventService = eventService;
    }

    public ReservationResponse book(
            ReservationRequest request, String username) {

        Event event = eventRepository.findById(request.eventId())
                .orElseThrow(() -> new RuntimeException("Event not found"));

        eventService.takeSeats(event.getId(), request.seats());

        Reservation reservation = Reservation.builder()
                .reservationCode("TKT-" +
                        UUID.randomUUID().toString()
                                .substring(0, 8).toUpperCase())
                .customerUsername(username)
                .eventId(event.getId())
                .seats(request.seats())
                .totalAmount(event.getTicketPrice() * request.seats())
                .status(ReservationStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();

        try {
            return toResponse(reservationRepository.save(reservation));
        } catch (RuntimeException e) {
            eventService.releaseSeats(event.getId(), request.seats());
            throw e;
        }
    }

    public List<ReservationResponse> getMyReservations(String username) {
        return reservationRepository.findByCustomerUsername(username)
                .stream().map(this::toResponse).toList();
    }

    public List<ReservationResponse> getAllReservations() {
        return reservationRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    public List<ReservationResponse> getOrganizerReservations(String username) {
        List<String> eventIds = eventRepository.findByOrganizer(username)
                .stream().map(Event::getId).toList();

        return reservationRepository.findAll().stream()
                .filter(r -> eventIds.contains(r.getEventId()))
                .map(this::toResponse).toList();
    }

    public void cancel(String id, String username, boolean isAdmin) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Reservation not found"));

        if (!isAdmin &&
                !reservation.getCustomerUsername().equals(username)) {
            throw new RuntimeException("You cannot cancel this reservation");
        }

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new RuntimeException("Reservation already cancelled");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        eventService.releaseSeats(
                reservation.getEventId(), reservation.getSeats());
    }

    private ReservationResponse toResponse(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getReservationCode(),
                r.getCustomerUsername(),
                r.getEventId(),
                r.getSeats(),
                r.getTotalAmount(),
                r.getStatus().name(),
                r.getCreatedAt()
        );
    }
}