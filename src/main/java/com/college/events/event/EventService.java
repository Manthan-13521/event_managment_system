package com.college.events.event;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class EventService {
    private final EventRepository events;
    private final RegistrationRepository registrations;
    public EventService(EventRepository events, RegistrationRepository registrations) {
        this.events = events; this.registrations = registrations;
    }
    public List<Event> upcoming() { return events.findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate.now()); }
    public long upcomingCount() { return events.countByEventDateGreaterThanEqual(LocalDate.now()); }
    public long registrationCount() { return registrations.count(); }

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
}
