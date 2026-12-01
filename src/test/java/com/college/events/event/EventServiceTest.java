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

    @Test void createsAnEventWithAnUnexposedManagementKeyHash() {
        Event created = event(20, 0);
        when(events.saveAndFlush(any(Event.class))).thenReturn(created);
        var managed = service.create(new EventService.EventDetails("Design night", "A studio jam", "Workshop", "Studio",
            LocalDate.now().plusDays(3), LocalTime.of(17, 0), 20, null));

        assertEquals(43, managed.managementKey().length());
        org.junit.jupiter.api.Assertions.assertNotEquals(managed.managementKey(), created.getManagementKeyHash());
    }

    @Test void onlyTheEventManagementKeyCanUpdateOrRemoveAnEvent() {
        Event owned = event(20, 0);
        String hash;
        try { hash = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest("host-key".getBytes(java.nio.charset.StandardCharsets.UTF_8))); }
        catch (java.security.NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
        owned.configureManagementKey(hash);
        when(events.findByIdForUpdate(7L)).thenReturn(Optional.of(owned));
        var details = new EventService.EventDetails("Updated", "New details", "Workshop", "Studio",
            LocalDate.now().plusDays(4), LocalTime.of(18, 0), 25, null);

        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class, () -> service.update(7L, "wrong-key", details));
        verify(events, never()).save(owned);
        service.update(7L, "host-key", details);
        assertEquals("Updated", owned.getTitle());
        verify(events).save(owned);
    }
}
