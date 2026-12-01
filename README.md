# Gather — College Event & Registration

A Spring Boot and Thymeleaf campus events demo focused on helping students discover activities and register. The project currently includes a responsive event discovery page and a database-backed event registration flow.

## Run locally

Requirements: Java 21 or newer and an internet connection for the first Gradle dependency download.

**macOS / Linux**

```sh
./gradlew bootRun
```

**Windows PowerShell**

```powershell
.\gradlew.bat bootRun
```

Open [http://localhost:8080](http://localhost:8080). The app creates an H2 file database at `./data/campus-events` and inserts six sample events only when the event table is empty. Registration records persist across restarts.

To use MySQL, create a database named `college_event_management`, then set the connection variables before starting the app:

```sh
DB_URL='jdbc:mysql://localhost:3306/college_event_management' DB_USER='root' DB_PASSWORD='your-password' ./gradlew bootRun
```

On Windows PowerShell:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/college_event_management'
$env:DB_USER='root'
$env:DB_PASSWORD='your-password'
.\gradlew.bat bootRun
```

## Deploy on Vercel

The repository includes `Dockerfile.vercel` and `vercel.json` for Vercel's Container runtime. Import this GitHub repository in Vercel, keep the project name `collage-event-java`, and deploy with the **Container** preset. The container activates the Vercel profile and uses in-memory H2 with the six sample events; no database is required. Set `DEMO_STUDENT_ROLL_NO` and `DEMO_STUDENT_PASSWORD` as **sensitive Production environment variables** to enable demo sign-in. Do not put the password in source control. Registration and event data are temporary and may reset when a Vercel instance restarts or scales. The normal local setup instead stores H2 data in `./data/campus-events`.

Hibernate creates or updates the tables on startup. Do not use `ddl-auto=update` as a production migration strategy.

## Included interactions

- Search events by title, category, or venue; filter by category and sort by date.
- Save events in browser local storage, browse a saved-only shortlist, switch light/dark themes, and use `⌘/Ctrl + K` to focus search.
- Explore a 12-event campus festival with event photography, fuller schedules and venue details, ticket prices, live capacity, and a seeded demo guest list.
- Open an event pass and register for free events or run a clearly labeled mock ticket checkout for priced events. The mock checkout never requests card details or charges money; the server still checks duplicate registrations and full events. A database uniqueness constraint protects duplicate sign-ups, and a row lock serializes capacity updates.
- Sign in to a short-lived demo student session using the roll number and password configured by the deployment owner. The session is stored in an HTTP-only, SameSite cookie; the app never sends the configured password to the page.
- Create an event, edit it from **My studio**, remove it when no one has registered, or download/share an `.ics` calendar invite. Each hosted event gets a random private management key; the key hash stays server-side while the key is kept in the creating browser.
- Countdown to the next event, a “Surprise me” picker, a celebratory confetti dialog after a registration or hosted event, responsive layouts, reduced-motion support, empty-search feedback, and accessible status messages.

## Current scope

This is a demonstration slice, not the complete system in the supplied master specification. The sign-in is one shared demo account, not a full account system with individual user records or roles. Student event registration remains open and asks for a name/email; registration deadlines and cancellation, attendance, certificates, and analytics are not implemented. Host event keys are browser-local. On Vercel, the database is in-memory and event/registration data can reset when instances restart, so this demo is not suitable for retaining real student records. Seeded guest counts are illustrative demo attendees, and the sample events are not official campus listings.

## Stack

- Java 21 bytecode, Spring Boot 3.5.16, Gradle
- Spring MVC, Thymeleaf, Spring Data JPA, Bean Validation
- H2 for local demo data; MySQL connector is included for a MySQL database
- HTML, CSS, JavaScript
