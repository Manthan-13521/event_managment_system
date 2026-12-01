package com.college.events.event;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

@Controller
@Validated
public class EventController {
    private final EventService service;
    private final String demoRollNo;
    public EventController(EventService service, @Value("${app.demo.roll-no:}") String demoRollNo) {
        this.service = service;
        this.demoRollNo = demoRollNo;
    }

    @GetMapping("/")
    public String home(Model model) {
        var upcomingEvents = service.upcoming();
        model.addAttribute("events", upcomingEvents);
        model.addAttribute("nextEvent", upcomingEvents.isEmpty() ? null : upcomingEvents.get(0));
        model.addAttribute("eventCount", service.upcomingCount());
        model.addAttribute("registrationCount", service.registrationCount());
        model.addAttribute("demoRollNo", demoRollNo);
        return "index";
    }

    @PostMapping("/api/events/{id}/register")
    @ResponseBody
    public ResponseEntity<Map<String, String>> register(@PathVariable Long id, @Valid @RequestBody RegistrationRequest request) {
        try {
            String message = service.register(id, request.name().trim(), request.email().trim().toLowerCase());
            boolean success = message.startsWith("You’re in!");
            return ResponseEntity.status(success ? 200 : 409).body(Map.of("message", message, "success", Boolean.toString(success)));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(409).body(Map.of("message", "You’re already registered for this event.", "success", "false"));
        }
    }

    @PostMapping("/api/events")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createEvent(@Valid @RequestBody EventRequest request) {
        var managed = service.create(request.toDetails());
        return ResponseEntity.created(URI.create("/api/events/" + managed.id()))
            .body(Map.of("id", managed.id(), "managementKey", managed.managementKey()));
    }

    @PutMapping("/api/events/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> updateEvent(@PathVariable Long id,
            @RequestHeader("X-Event-Key") String key, @Valid @RequestBody EventRequest request) {
        try {
            service.update(id, key, request.toDetails());
            return ResponseEntity.ok(Map.of("message", "Your event details are updated."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(403).body(Map.of("message", ex.getMessage()));
        }
    }

    @DeleteMapping("/api/events/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, String>> deleteEvent(@PathVariable Long id, @RequestHeader("X-Event-Key") String key) {
        try {
            service.delete(id, key);
            return ResponseEntity.ok(Map.of("message", "Your event has been removed."));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(403).body(Map.of("message", ex.getMessage()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(409).body(Map.of("message", ex.getMessage()));
        }
    }

    public record RegistrationRequest(@NotBlank String name, @NotBlank @Email String email) {}
    public record EventRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 1400) String description,
        @NotBlank @Pattern(regexp = "Technical|Cultural|Sports|Workshop|Seminar|Hackathon|Other") String category,
        @NotBlank @Size(max = 160) String venue,
        @NotNull @FutureOrPresent java.time.LocalDate eventDate,
        @NotNull java.time.LocalTime startTime,
        @Min(1) @Max(5000) int capacity,
        @NotNull @DecimalMin("0.00") @Digits(integer = 7, fraction = 2) BigDecimal price,
        @Size(max = 500) @Pattern(regexp = "https?://.*") String imageUrl
    ) {
        EventService.EventDetails toDetails() {
            return new EventService.EventDetails(title, description, category, venue, eventDate, startTime, capacity, price, imageUrl);
        }
    }
}
