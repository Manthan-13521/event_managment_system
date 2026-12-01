package com.college.events.event;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;

@Entity
@Table(name = "events")
public class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String title;
    @Column(nullable = false, length = 1400) private String description;
    @Column(nullable = false) private String category;
    @Column(nullable = false) private String venue;
    @Column(nullable = false) private LocalDate eventDate;
    @Column(nullable = false) private LocalTime startTime;
    @Column(nullable = false) private int capacity;
    @Column(nullable = false) private int registered = 0;
    @Column(nullable = false, precision = 10, scale = 2, columnDefinition = "DECIMAL(10,2) DEFAULT 0 NOT NULL")
    private BigDecimal price = BigDecimal.ZERO;
    private String imageUrl;
    private String accent;
    @Column(length = 64) private String managementKeyHash;

    protected Event() {}

    public Event(String title, String description, String category, String venue, LocalDate eventDate,
                 LocalTime startTime, int capacity, String imageUrl, String accent) {
        this(title, description, category, venue, eventDate, startTime, capacity, imageUrl, accent, BigDecimal.ZERO, 0);
    }

    public Event(String title, String description, String category, String venue, LocalDate eventDate,
                 LocalTime startTime, int capacity, String imageUrl, String accent, BigDecimal price, int registered) {
        this.title = title; this.description = description; this.category = category; this.venue = venue;
        this.eventDate = eventDate; this.startTime = startTime; this.capacity = capacity;
        this.imageUrl = imageUrl; this.accent = accent; this.price = price; this.registered = registered;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }
    public String getVenue() { return venue; }
    public LocalDate getEventDate() { return eventDate; }
    public LocalTime getStartTime() { return startTime; }
    public int getCapacity() { return capacity; }
    public int getRegistered() { return registered; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getAccent() { return accent; }
    public String getManagementKeyHash() { return managementKeyHash; }
    public int getAvailable() { return Math.max(0, capacity - registered); }
    public void addRegistration() { registered++; }
    public void configureManagementKey(String hash) { this.managementKeyHash = hash; }
    public void updateDetails(String title, String description, String category, String venue,
                              LocalDate eventDate, LocalTime startTime, int capacity, BigDecimal price, String imageUrl) {
        this.title = title; this.description = description; this.category = category; this.venue = venue;
        this.eventDate = eventDate; this.startTime = startTime; this.capacity = capacity; this.price = price; this.imageUrl = imageUrl;
    }
}
