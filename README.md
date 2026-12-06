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

## Task 2. HTTP-requests

| Method | URL | Action |
|---|---|---|
| GET | `/api/v1/items` | show all (`?search=` — filter by name) |
| POST | `/api/v1/items` | create one (validated: `@NotBlank`, `@PositiveOrZero`, …) |
| GET | `/api/v1/items/{id}` | read one (`404` if absent) |
| PUT | `/api/v1/items/{id}` | full update |
| PATCH | `/api/v1/items/{id}` | partial update |
| DELETE | `/api/v1/items/{id}` | delete one |

10 requests with response tests: [`http/http-requests.http`](http/http-requests.http) →
IntelliJ IDEA: **Run all requests** — 10 tests passed.

## Task 3. Basic Authorization

Spring Security (`config/SecurityConfig`): every request requires **HTTP Basic** authorization,
user **admin / admin** (BCrypt, in-memory). Without credentials → `401` + `WWW-Authenticate: Basic`.

* [`http/basic-authorization.http`](http/basic-authorization.http) — the 10 requests from Task 2 with
  `Authorization: Basic admin admin` (10 tests passed).
* [`http/basic-authorization-negative.http`](http/basic-authorization-negative.http) — no / wrong credentials → `401`.

## Task 4. CSRF & Audit

**CSRF** (`SecurityConfig`): `CookieCsrfTokenRepository` keeps the token in the `XSRF-TOKEN` cookie;
every POST / PUT / PATCH / DELETE must send it back in the `X-XSRF-TOKEN` header, otherwise `403`.
`CsrfTokenResponseHeaderFilter` also returns the token in the `X-XSRF-TOKEN` response header.

**Audit** (Spring Data JPA Auditing, `audit/Auditable`, `audit/AuditConfig`): every item stores
`createdBy`, `createdAt`, `updatedBy`, `updatedAt`; the user is taken from Spring Security.

* [`http/csrf-audit.http`](http/csrf-audit.http) — **5 requests: show all, read one, create one, update one, delete one** (5 tests passed).
* [`http/csrf-audit-checks.http`](http/csrf-audit-checks.http) — no / forged CSRF token → `403`.

## Task 5. Multi-user

| User / password | Role | Items: GET | POST / PUT / PATCH | DELETE |
|---|---|---|---|---|
| admin / admin | ADMIN | ✔ | ✔ | ✔ |
| manager / manager | MANAGER | ✔ | ✔ | ✘ 403 |
| user / user | USER | ✔ | ✘ 403 | ✘ 403 |

Users: `user/DemoUsers`, rules: `SecurityConfig` (`requestMatchers(...).hasAnyRole(...)`).
10 requests: [`http/multi-user.http`](http/multi-user.http) (10 tests passed).

## Task 6. Annotations

Method security is enabled in `config/MethodSecurityConfig`
(`@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)`). Annotated routes:

| Route | Annotation | Access |
|---|---|---|
| `GET /api/v1/users/me` | `@PreAuthorize("isAuthenticated()")` | any user |
| `GET /api/v1/users` | `@PreAuthorize("hasRole('ADMIN')")` | ADMIN |
| `GET /api/v1/users/{username}` | `@PreAuthorize("hasRole('ADMIN') or #username == authentication.name")` | ADMIN or the owner |
| `GET /api/v1/reports/stock` | `@Secured({"ROLE_MANAGER", "ROLE_ADMIN"})` | MANAGER, ADMIN |
| `GET /api/v1/reports/expensive` | `@RolesAllowed("ADMIN")` | ADMIN |

10 requests via different users: [`http/annotations.http`](http/annotations.http) (10 tests passed).

## Task 7. Access testing

10 JUnit 5 tests (`src/test/java/.../AccessTests.java`, `@SpringBootTest` + MockMvc + `spring-security-test`):
anonymous / wrong password → 401, USER / MANAGER / ADMIN rights on items, CSRF, `@PreAuthorize`, `@Secured`.

Run: right-click `AccessTests` → **Run 'AccessTests'** (or `mvn test`) — 10 tests passed.

## Task 8. JWT

`POST /api/v1/auth/login` with `{"username": "admin", "password": "admin"}` returns a JWT
(HS256, claims `iss`, `sub`, `iat`, `exp`, `jti`, `roles`), signed by `auth/JwtService`.
The API accepts it in `Authorization: Bearer <token>` (Spring OAuth2 Resource Server, `auth/JwtConfig`).
For Bearer requests CSRF is not required (the token is not a cookie).

* Postman: import [`postman/web-security.postman_collection.json`](postman/web-security.postman_collection.json) (folders for Tasks 2–10) → folder **Task 8. JWT** → *Login as admin*.
* Copy `accessToken` → paste into https://jwt.io → screenshot of the decoded token.
* The same in IntelliJ: [`http/jwt.http`](http/jwt.http).

## Task 9. JWT Impl

10 requests with JWT of different users to routes with different authorities —
Postman folder **Task 9. JWT Impl** (or [`http/jwt-impl.http`](http/jwt-impl.http)).
Screenshots: [`screenshots/task-9`](screenshots/task-9).

## Task 10. JWT Audit

`audit/AuditFilter` writes an **audit note** for every API request: time, user, auth type
(`JWT` / `BASIC` / `ANONYMOUS`), JWT id (`jti`), method, path, HTTP status, IP.

| Route | Access |
|---|---|
| `GET /api/v1/audit?limit=&username=` | ADMIN |
| `GET /api/v1/audit/{id}` | ADMIN |
| `GET /api/v1/audit/me` | any user — own notes |

5 requests with JWT: Postman folder **Task 10. JWT Audit** (or [`http/jwt-audit.http`](http/jwt-audit.http)).
