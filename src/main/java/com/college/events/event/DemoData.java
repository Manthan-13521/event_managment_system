package com.college.events.event;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DemoData implements CommandLineRunner {
    private final EventRepository events;
    private final RegistrationRepository registrations;

    public DemoData(EventRepository events, RegistrationRepository registrations) {
        this.events = events;
        this.registrations = registrations;
    }

    @Override
    @Transactional
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        List<Event> festival = List.of(
            event("Build for tomorrow.", "A 24-hour hackathon for the ideas you can’t stop thinking about. Form a crew, pick a real campus problem, build a working prototype, and pitch to mentors at the closing showcase. Includes meals, maker-lab access, and a team kit.", "Hackathon", "Innovation Lab · Block C", today.plusDays(3), LocalTime.of(9, 0), 120, 32, 99, "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1200&q=85", "violet"),
            event("The sound of us", "A golden-hour open-air concert with student bands, a guest DJ, and a finale built for the whole campus to sing along. Gates open early for food stalls and the front-row lawn. Bring your ID and a friend.", "Cultural", "The Open Air Theatre", today.plusDays(5), LocalTime.of(17, 30), 240, 56, 149, "https://images.unsplash.com/photo-1506157786151-b8491531f063?auto=format&fit=crop&w=1200&q=85", "coral"),
            event("Ideas worth sharing", "Six sharp, ten-minute talks from students, researchers, and makers. Expect live demos, curious questions, and a relaxed mixer afterwards. Come for one idea; leave with a dozen new rabbit holes to explore.", "Seminar", "Auditorium 2", today.plusDays(7), LocalTime.of(14, 0), 90, 28, 0, "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?auto=format&fit=crop&w=1200&q=85", "blue"),
            event("Play beyond the game", "A spirited inter-department tournament with five-a-side football, basketball, relay sprints, and a cheering zone. Teams can register on arrival; first-timers and spectators are very welcome. Water and basic sports gear included.", "Sports", "University Sports Ground", today.plusDays(10), LocalTime.of(8, 0), 180, 41, 49, "https://images.unsplash.com/photo-1461896836934-ffe607ba8211?auto=format&fit=crop&w=1200&q=85", "green"),
            event("Make something that matters", "A hands-on design sprint where mixed-discipline teams turn a campus pain point into a clickable prototype. Coaches will help you map the problem, sketch a solution, and present a mini-demo. Materials and chai are on us.", "Workshop", "Design Studio · Floor 1", today.plusDays(12), LocalTime.of(11, 0), 48, 22, 79, "https://images.unsplash.com/photo-1552664730-d307ca884978?auto=format&fit=crop&w=1200&q=85", "amber"),
            event("Code. Create. Compete.", "A fast-paced technical challenge with puzzles, creative coding, and a few surprises along the way. Work solo or pair up, collect points across three rounds, then stay for the after-hours showcase of the wildest builds.", "Technical", "Computer Science Hall", today.plusDays(16), LocalTime.of(10, 0), 80, 34, 129, "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=85", "pink"),
            event("SparkTank: the campus pitch", "Turn a class project, side hustle, or half-formed idea into a three-minute pitch. Founders and faculty share practical feedback, then the audience votes for a demo-day favourite. No business plan required—just curiosity.", "Technical", "Founders’ Lounge", today.plusDays(18), LocalTime.of(16, 0), 100, 27, 59, "https://images.unsplash.com/photo-1521737711867-e3b97375f902?auto=format&fit=crop&w=1200&q=85", "violet"),
            event("Raga, rhythm & rooftop", "A live fusion set moves from acoustic campus favourites to a full dance-floor finale. Grab a rooftop view, catch the opening percussion circle, and meet the collectives behind the sound. Entry includes a festival wristband.", "Cultural", "Skyline Terrace", today.plusDays(20), LocalTime.of(18, 30), 220, 49, 199, "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?auto=format&fit=crop&w=1200&q=85", "coral"),
            event("Chai & Chapters", "An easy-going literary evening: open mic, short readings, zine swaps, and a quiet corner for people who would rather listen. Bring a poem, a page, or absolutely nothing. Tea and the first cup of chai are free.", "Cultural", "The Reading Room", today.plusDays(22), LocalTime.of(17, 0), 70, 19, 0, "https://images.unsplash.com/photo-1455390582262-044cdead277a?auto=format&fit=crop&w=1200&q=85", "amber"),
            event("Campus food carnival", "A full afternoon of student-run food stalls, regional favourites, dessert pop-ups, and a friendly cook-off judged by the crowd. Your pass includes tasting tokens; bring a reusable bottle and explore every corner of the quad.", "Cultural", "Central Quad", today.plusDays(24), LocalTime.of(12, 0), 300, 78, 99, "https://images.unsplash.com/photo-1504674900247-0877df9cc836?auto=format&fit=crop&w=1200&q=85", "pink"),
            event("Lens & Light photo walk", "Take a guided photo walk through the old campus, gardens, and busy workshop corridors. Learn quick composition tricks, trade shots with other creators, then submit one frame for the closing gallery wall. Any phone or camera works.", "Workshop", "Meet at the Clock Tower", today.plusDays(26), LocalTime.of(7, 30), 45, 17, 49, "https://images.unsplash.com/photo-1452587925148-ce544e77e70d?auto=format&fit=crop&w=1200&q=85", "blue"),
            event("Starlight: cinema on the lawn", "A campus-wide movie night under the open sky, with floor cushions, a snack counter, and a short student-film warm-up. Doors open before sunset; bring a light layer and settle in with your group.", "Cultural", "Amphitheatre Lawn", today.plusDays(28), LocalTime.of(19, 0), 260, 61, 0, "https://images.unsplash.com/photo-1478720568477-152d9b164e26?auto=format&fit=crop&w=1200&q=85", "green")
        );

        List<Registration> sampleGuests = new ArrayList<>();
        for (Event event : festival) {
            if (events.existsByTitleAndManagementKeyHashIsNull(event.getTitle())) continue;
            events.save(event);
            for (int guest = 1; guest <= event.getRegistered(); guest++) {
                String suffix = String.format("%02d-%03d", event.getId(), guest);
                sampleGuests.add(new Registration(event, "Demo attendee " + guest, "demo+" + suffix + "@campus.invalid"));
            }
        }
        registrations.saveAll(sampleGuests);
    }

    private Event event(String title, String description, String category, String venue, LocalDate date,
                        LocalTime time, int capacity, int sampleGuests, int price, String image, String accent) {
        return new Event(title, description, category, venue, date, time, capacity, image, accent,
            BigDecimal.valueOf(price), sampleGuests);
    }
}
