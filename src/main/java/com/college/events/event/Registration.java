package com.college.events.event;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "registrations", uniqueConstraints = @UniqueConstraint(columnNames = {"event_id", "student_email"}))
public class Registration {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY) @JoinColumn(name = "event_id") private Event event;
    @Column(name = "student_name", nullable = false) private String studentName;
    @Column(name = "student_email", nullable = false) private String studentEmail;
    @Column(nullable = false) private LocalDateTime registeredAt = LocalDateTime.now();
    protected Registration() {}
    public Registration(Event event, String name, String email) { this.event = event; this.studentName = name; this.studentEmail = email; }
}
