package com.college.events.event;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class DemoData implements CommandLineRunner {
    private final EventRepository events;
    public DemoData(EventRepository events) { this.events = events; }
    @Override public void run(String... args) {
        if (events.count() > 0) return;
        LocalDate today = LocalDate.now();
        events.saveAll(List.of(
            new Event("Build for tomorrow.", "A 24-hour campus hackathon to turn bold ideas into useful things. Find your people, pick a problem, and ship something real.", "Hackathon", "Innovation Lab · Block C", today.plusDays(3), LocalTime.of(9, 0), 120, "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1200&q=85", "violet"),
            new Event("The sound of us", "An evening of live music, unexpected collaborations, and the bands making our campus feel like home.", "Cultural", "The Open Air Theatre", today.plusDays(5), LocalTime.of(17, 30), 240, "https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1200&q=85", "coral"),
            new Event("Ideas worth sharing", "Researchers and makers take the stage for short, surprising talks about the work that keeps them curious.", "Seminar", "Auditorium 2", today.plusDays(7), LocalTime.of(14, 0), 90, "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&w=1200&q=85", "blue"),
            new Event("Play beyond the game", "A friendly inter-department tournament with quick matches, good energy, and room for every skill level.", "Sports", "University Sports Ground", today.plusDays(10), LocalTime.of(8, 0), 180, "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=1200&q=85", "green"),
            new Event("Make something that matters", "A hands-on design sprint: learn the basics, team up, and prototype an idea for a better campus.", "Workshop", "Design Studio · Floor 1", today.plusDays(12), LocalTime.of(11, 0), 48, "https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=1200&q=85", "amber"),
            new Event("Code. Create. Compete.", "A fast-paced technical challenge with puzzles, creative coding, and a few surprises along the way.", "Technical", "Computer Science Hall", today.plusDays(16), LocalTime.of(10, 0), 80, "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=85", "pink")
        ));
    }
}
