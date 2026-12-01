package com.college.events.event;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Controller
@Validated
public class EventController {
    private final EventService service;
    public EventController(EventService service) { this.service = service; }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("events", service.upcoming());
        model.addAttribute("eventCount", service.upcomingCount());
        model.addAttribute("registrationCount", service.registrationCount());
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

    public record RegistrationRequest(@NotBlank String name, @NotBlank @Email String email) {}
}
