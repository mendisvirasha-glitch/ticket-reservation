package com.example.ticket_reservation.dto;

import java.time.LocalDateTime;

public record ReservationResponse(
        String id,
        String reservationCode,
        String customerUsername,
        String eventId,
        int seats,
        double totalAmount,
        String status,
        LocalDateTime createdAt
) {}