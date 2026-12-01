package com.college.events.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.List;
import java.math.BigDecimal;

@Service
public class EventService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final EventRepository events;
    private final RegistrationRepository registrations;
    public EventService(EventRepository events, RegistrationRepository registrations) {
        this.events = events; this.registrations = registrations;
    }
    public List<Event> upcoming() { return events.findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate.now()); }
    public long upcomingCount() { return events.countByEventDateGreaterThanEqual(LocalDate.now()); }
    public long registrationCount() { return registrations.count(); }

    @Transactional
    public ManagedEvent create(EventDetails details) {
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        Event event = new Event(details.title().trim(), details.description().trim(), details.category(), details.venue().trim(),
            details.eventDate(), details.startTime(), details.capacity(), details.imageUrl(), "violet", details.price(), 0);
        event.configureManagementKey(sha256(token));
        Event saved = events.saveAndFlush(event);
        return new ManagedEvent(saved.getId(), token);
    }

    @Transactional
    public void update(Long id, String key, EventDetails details) {
        Event event = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("This event could not be found."));
        requireOwner(event, key);
        event.updateDetails(details.title().trim(), details.description().trim(), details.category(), details.venue().trim(),
            details.eventDate(), details.startTime(), Math.max(details.capacity(), event.getRegistered()), details.price(), details.imageUrl());
        events.save(event);
    }

    @Transactional
    public void delete(Long id, String key) {
        Event event = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("This event could not be found."));
        requireOwner(event, key);
        if (event.getRegistered() > 0) throw new IllegalStateException("An event with registrations can’t be removed. Edit its details instead.");
        events.delete(event);
    }

    private void requireOwner(Event event, String key) {
        if (event.getManagementKeyHash() == null || key == null
            || !MessageDigest.isEqual(sha256(key).getBytes(StandardCharsets.US_ASCII), event.getManagementKeyHash().getBytes(StandardCharsets.US_ASCII))) {
            throw new IllegalArgumentException("This management link isn’t valid for that event.");
        }
    }

    private String sha256(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Required hashing algorithm is unavailable.", ex);
        }
    }

    @Transactional
    public String register(Long id, String name, String email) {
        Event event = events.findByIdForUpdate(id).orElseThrow(() -> new IllegalArgumentException("This event could not be found."));
        if (event.getEventDate().isBefore(LocalDate.now())) return "This event has already taken place.";
        if (registrations.existsByEventIdAndStudentEmail(id, email)) return "You’re already on the guest list for this event.";
        if (event.getAvailable() < 1) return "This event is full. Try another event.";
        registrations.saveAndFlush(new Registration(event, name, email));
        event.addRegistration();
        events.save(event);
        return "You’re in! Your spot is saved.";
    }

    public record EventDetails(String title, String description, String category, String venue,
                              LocalDate eventDate, java.time.LocalTime startTime, int capacity,
                              BigDecimal price, String imageUrl) {
        public EventDetails(String title, String description, String category, String venue,
                            LocalDate eventDate, java.time.LocalTime startTime, int capacity, String imageUrl) {
            this(title, description, category, venue, eventDate, startTime, capacity, BigDecimal.ZERO, imageUrl);
        }
    }
    public record ManagedEvent(Long id, String managementKey) {}
}
