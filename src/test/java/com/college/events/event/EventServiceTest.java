package com.college.events.event;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {
    @Mock EventRepository events;
    @Mock RegistrationRepository registrations;
    EventService service;

    @BeforeEach void setUp() { service = new EventService(events, registrations); }

    private Event event(int capacity, int registered) {
        Event event = new Event("Campus concert", "Live music", "Cultural", "Main lawn",
            LocalDate.now().plusDays(2), LocalTime.of(18, 0), capacity, null, "coral");
        for (int i = 0; i < registered; i++) event.addRegistration();
        return event;
    }

    @Test void rejectsAnExistingRegistration() {
        when(events.findByIdForUpdate(7L)).thenReturn(Optional.of(event(40, 1)));
        when(registrations.existsByEventIdAndStudentEmail(7L, "student@college.edu")).thenReturn(true);

        assertEquals("You’re already on the guest list for this event.",
            service.register(7L, "Student", "student@college.edu"));
        verify(registrations, never()).saveAndFlush(any());
    }

    @Test void rejectsRegistrationWhenCapacityIsFull() {
        when(events.findByIdForUpdate(7L)).thenReturn(Optional.of(event(1, 1)));
        when(registrations.existsByEventIdAndStudentEmail(7L, "student@college.edu")).thenReturn(false);

        assertEquals("This event is full. Try another event.",
            service.register(7L, "Student", "student@college.edu"));
        verify(registrations, never()).saveAndFlush(any());
    }

    @Test void storesTheRegistrationAndUpdatesTheEventCount() {
        Event event = event(10, 2);
        when(events.findByIdForUpdate(7L)).thenReturn(Optional.of(event));
        when(registrations.existsByEventIdAndStudentEmail(7L, "student@college.edu")).thenReturn(false);

        assertEquals("You’re in! Your spot is saved.", service.register(7L, "Student", "student@college.edu"));
        assertEquals(3, event.getRegistered());
        verify(registrations).saveAndFlush(any(Registration.class));
        verify(events).save(event);
    }
}
