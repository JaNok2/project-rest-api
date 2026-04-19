# Project REST API

Spring Boot backend with JWT authentication, role-based access, and a calendar/events module.
Basically a real-world style API — user management, events with RSVP and attendance,
notifications with scheduled reminders, and Swagger UI for trying things out.

## What it does

- **Login with JWT** — `POST /auth/login` returns a token, Spring Security validates it on every request
- **3 roles** — `ADMIN`, `USER_EDIT`, `USER` (controlled per endpoint)
- **Users** — CRUD, self-service profile, change password, upload avatar
- **Calendar events** — create, reschedule, cancel, add/remove participants
- **RSVP & attendance** — participants accept/decline, admins mark attendance per event
- **Notifications** — in-app notifications + a scheduled job that sends event reminders based on each user's `remindBeforeMinutes`
- **Audit logs** — login attempts and event actions stored for admin review
- **Custom validation** — `@Nip` annotation with proper Polish tax ID checksum
- **Swagger UI** — interactive API docs at `/swagger-ui.html`

## Stack

- Java 17
- Spring Boot 3.3 (Web, Security, Data JPA, Validation)
- Hibernate / JPA + MySQL 8
- JJWT 0.12 for JWT, BCrypt for passwords
- springdoc-openapi 2.6 (Swagger UI)
- Maven

## Project structure

```
src/main/java/com/project
├── ProjectRestApiApplication.java    # entry point
├── auth/        # JWT filter, login, token util
├── calendar/    # events, participants, controllers, services
├── common/      # ApiError, exception handler, @Nip validator
├── config/      # Security, CORS, Web, OpenAPI config
├── logs/        # auth and event logs for admins
├── notify/      # notifications + scheduled reminders
└── user/        # user entity, controller, self-service
```

## How to run

### 1. Create MySQL database

```sql
CREATE DATABASE project_rest_api
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

### 2. Configure env vars

```bash
cp .env.example .env
```

Fill in `DB_USERNAME`, `DB_PASSWORD`, and a strong `JWT_SECRET` (32+ chars):

```bash
openssl rand -hex 32
```

Then export them (or use `direnv`, or your IDE's run config).

### 3. Run

```bash
mvn spring-boot:run
```

App starts on `http://localhost:8083`.

## Using Swagger UI

Open `http://localhost:8083/swagger-ui.html`.

1. Call `POST /auth/login` with your `loginOrEmail` + `password`
2. Copy the `token` from the response
3. Click **Authorize** (top right) and paste the token
4. Now all endpoints you have access to will work

## Main endpoints

### Auth
| Method | Path          | Who           |
| ------ | ------------- | ------------- |
| POST   | `/auth/login` | public        |
| GET    | `/auth/me`    | authenticated |

### Users
| Method | Path                    | Who                   |
| ------ | ----------------------- | --------------------- |
| POST   | `/users`                | ADMIN                 |
| GET    | `/users/{id}`           | ADMIN, USER_EDIT      |
| PATCH  | `/users/{id}`           | ADMIN                 |
| DELETE | `/users/{id}`           | ADMIN                 |
| GET    | `/users/me`             | authenticated         |
| PATCH  | `/users/me`             | authenticated         |
| POST   | `/users/me/password`    | authenticated         |
| POST   | `/users/me/avatar`      | authenticated         |

### Calendar
| Method | Path                                    | Who                   |
| ------ | --------------------------------------- | --------------------- |
| GET    | `/calendar/events?from=...&to=...`      | authenticated         |
| POST   | `/calendar/events`                      | authenticated         |
| PATCH  | `/calendar/events/{id}`                 | creator or ADMIN      |
| PATCH  | `/calendar/events/{id}/time`            | creator or ADMIN      |
| POST   | `/calendar/events/{id}/participants`    | creator or ADMIN      |
| POST   | `/calendar/events/{id}/rsvp`            | participant           |

### Admin
| Method | Path                   | Who   |
| ------ | ---------------------- | ----- |
| GET    | `/admin/logs/**`       | ADMIN |
| GET    | `/admin/attendance/**` | ADMIN |

## Notes

- Passwords hashed with BCrypt
- JWT secret must be 32+ chars (checked at startup)
- All secrets come from env vars, nothing hardcoded
- CSRF is disabled — the API is stateless and token-based

## Tests

```bash
mvn test
```

The smoke test uses H2 in memory so it runs without needing MySQL.
