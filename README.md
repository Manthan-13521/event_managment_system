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

The repository includes `Dockerfile.vercel` and `vercel.json` for Vercel's Container runtime. Import this GitHub repository in Vercel, keep the project name `collage-event-java`, and deploy with the **Container** preset. This gives the requested `collage-event-java.vercel.app` domain if that global Vercel name is available. No database setup or environment variables are required: the container activates the Vercel profile and uses in-memory H2 with the six sample events. Registration data is temporary and may reset when a Vercel instance restarts or scales. The normal local setup instead stores H2 data in `./data/campus-events`.

Hibernate creates or updates the tables on startup. Do not use `ddl-auto=update` as a production migration strategy.

## Included interactions

- Search events by title, category, or venue; filter by category and sort by date.
- Save events in browser local storage, switch light/dark themes, and use `⌘/Ctrl + K` to focus search.
- Open event details and submit a name/email registration. The server checks for duplicate registrations and full events. A database uniqueness constraint protects duplicate sign-ups, and a row lock serializes capacity updates.
- Responsive layouts, reduced-motion support, empty-search feedback, and accessible status messages.

## Current scope

This is an early demonstration slice, not the complete system in the supplied master specification. User accounts, Spring Security roles, organizer/admin CRUD, registration deadlines and cancellation, attendance, certificates, REST APIs beyond registration, and analytics are not implemented yet. The demo registration endpoint is intentionally unauthenticated and should not be exposed as a production service. Sample events are starter content, not official campus listings.

## Stack

- Java 21 bytecode, Spring Boot 3.5.16, Gradle
- Spring MVC, Thymeleaf, Spring Data JPA, Bean Validation
- H2 for local demo data; MySQL connector is included for a MySQL database
- HTML, CSS, JavaScript
