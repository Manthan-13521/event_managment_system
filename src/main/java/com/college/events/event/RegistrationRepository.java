package com.college.events.event;

import org.springframework.data.jpa.repository.JpaRepository;
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    boolean existsByEventIdAndStudentEmail(Long eventId, String email);
    long count();
}
