# Web-application security — labs

Liubkivskiy Yurii, 444 CK · Spring Boot 3 + Spring Security 6 · Java 17+

Every task is a separate commit with a git tag: `task-1`, `task-2`, … — open a tag on GitHub
(e.g. `/tree/task-3`) to see the project exactly as it was for that task.

## Run

Open the folder in IntelliJ IDEA (it imports Maven automatically) and run `WebSecurityApplication`,
or from a terminal: `mvn spring-boot:run`.

The app starts on http://localhost:8080 with an in-memory H2 database and three demo items (ids 1–3).

## Task 1. Simple web-application

* Spring Boot app, entity `Item` (name, description, price, quantity), JPA + H2.
* REST controller `ItemController` → `/api/v1/items` (GET all, GET one, POST, PUT, DELETE).
* Page http://localhost:8080/ shows the items table.
