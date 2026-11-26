package com.example.ticket_reservation.controller;

import com.example.ticket_reservation.dto.*;
import com.example.ticket_reservation.service.ReservationService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ReservationResponse book(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {
        return reservationService.book(request, authentication.getName());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<ReservationResponse> getMyReservations(
            Authentication authentication) {
        return reservationService.getMyReservations(authentication.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ORGANIZER')")
    public List<ReservationResponse> getReservations(
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        return isAdmin
                ? reservationService.getAllReservations()
                : reservationService.getOrganizerReservations(
                        authentication.getName());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
    public String cancel(
            @PathVariable String id,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));

        reservationService.cancel(
                id, authentication.getName(), isAdmin);

        return "Reservation cancelled successfully";
    }
}