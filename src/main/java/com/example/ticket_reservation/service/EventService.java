package com.example.ticket_reservation.service;

import com.example.ticket_reservation.dto.*;
import com.example.ticket_reservation.model.Event;
import com.example.ticket_reservation.model.Role;
import com.example.ticket_reservation.repository.EventRepository;
import com.example.ticket_reservation.repository.ReservationRepository;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final MongoTemplate mongoTemplate;

    public EventService(EventRepository eventRepository,
                        ReservationRepository reservationRepository,
                        MongoTemplate mongoTemplate) {
        this.eventRepository = eventRepository;
        this.reservationRepository = reservationRepository;
        this.mongoTemplate = mongoTemplate;
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::toResponse).toList();
    }

    public EventResponse getEvent(String id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return toResponse(event);
    }

    public EventResponse createEvent(EventRequest request, String username) {
        Event event = Event.builder()
                .name(request.name())
                .description(request.description())
                .venue(request.venue())
                .eventDate(request.eventDate())
                .totalSeats(request.totalSeats())
                .availableSeats(request.totalSeats())
                .ticketPrice(request.ticketPrice())
                .organizer(username)
                .build();

        return toResponse(eventRepository.save(event));
    }

    public EventResponse updateEvent(String id, EventRequest request,
                                     String username, boolean isAdmin) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        if (!isAdmin && !event.getOrganizer().equals(username)) {
            throw new RuntimeException("You cannot edit another organizer's event");
        }

        if (request.totalSeats() < event.getTotalSeats()
                - event.getAvailableSeats()) {
            throw new RuntimeException("Cannot reduce seats below tickets already sold");
        }

        event.setName(request.name());
        event.setDescription(request.description());
        event.setVenue(request.venue());
        event.setEventDate(request.eventDate());
        event.setAvailableSeats(
                request.totalSeats()
                        - (event.getTotalSeats() - event.getAvailableSeats()));
        event.setTotalSeats(request.totalSeats());
        event.setTicketPrice(request.ticketPrice());

        return toResponse(eventRepository.save(event));
    }

    public void deleteEvent(String id) {
        if (reservationRepository.existsByEventIdAndStatus(
                id, com.example.ticket_reservation.model.ReservationStatus.CONFIRMED)) {
            throw new RuntimeException("Cannot delete an event with active reservations");
        }
        eventRepository.deleteById(id);
    }

    public void takeSeats(String eventId, int seats) {
        Query query = new Query(Criteria.where("_id").is(eventId)
                .and("availableSeats").gte(seats));

        Update update = new Update().inc("availableSeats", -seats);

        Event updated = mongoTemplate.findAndModify(
                query, update, Event.class);

        if (updated == null) {
            throw new RuntimeException("Not enough seats available");
        }
    }

    public void releaseSeats(String eventId, int seats) {
        Query query = new Query(Criteria.where("_id").is(eventId)
                .and("availableSeats").lte(
                        eventRepository.findById(eventId)
                                .map(Event::getTotalSeats).orElse(0) - seats));

        Update update = new Update().inc("availableSeats", seats);

        mongoTemplate.updateFirst(query, update, Event.class);
    }

    private EventResponse toResponse(Event event) {
        return new EventResponse(
                event.getId(), event.getName(), event.getDescription(),
                event.getVenue(), event.getEventDate(),
                event.getTotalSeats(), event.getAvailableSeats(),
                event.getTicketPrice(), event.getOrganizer());
    }
}