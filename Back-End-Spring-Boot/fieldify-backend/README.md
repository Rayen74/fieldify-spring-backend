# Fieldify Backend

REST API backend for **Fieldify**, a sports facility booking and match-invitation platform built with **Java 21** and **Spring Boot 4.1.2**.

---

## Tech Stack

- **Java**: 21
- **Framework**: Spring Boot 4.1.2 (Web MVC, Spring Data JPA, Validation, Mail)
- **ORM**: Hibernate 7
- **Database**: H2 (`file:./data/fieldifydb` in `dev`, in-memory in `test`), PostgreSQL runtime driver included
- **Build Tool**: Maven Wrapper (`mvnw` / `mvnw.cmd`)
- **Server Port**: `8081`

---

## Project Structure

```text
fieldify-backend/
├── src/main/java/com/fieldify/fieldifybackend/
│   ├── config/          # DataInitializer, DemoDataSeeder, DemoDataProperties, PasswordEncoder, WebConfig
│   ├── controller/      # Auth, Terrain, User, Reservation, Manager, Invitation, Upload, DevDemoData
│   ├── dto/             # Request/Response DTOs and PagedResponse
│   ├── model/           # JPA entities (User, Sport, Terrain, Reservation, Invitation, OtpVerification)
│   ├── repository/      # Spring Data JPA repositories
│   └── service/         # Business logic services
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-prod.properties
│   └── static/          # Static assets and terrain images (/images/**)
├── src/test/resources/
│   └── application-test.properties
└── uploads/             # Uploaded terrain images (/uploads/**)
```

---

## Running the Application

### Prerequisites
- **JDK 21** (`JAVA_HOME` configured)

### Start in Development Mode (`dev` profile is active by default)

```powershell
.\mvnw.cmd spring-boot:run
```

Or package and run the JAR:

```powershell
.\mvnw.cmd package -DskipTests
java -jar target\fieldify-backend-0.0.1-SNAPSHOT.jar
```

The server starts on **`http://localhost:8081`**.

### Run Tests (`test` profile)

```powershell
.\mvnw.cmd test
```

---

## Profiles & Database Persistence

| Profile | Database | `ddl-auto` | Demo Seeder | H2 Console |
|---|---|---|---|---|
| `dev` *(default)* | `jdbc:h2:file:./data/fieldifydb` | `update` | Enabled (`app.demo-data.enabled=true`) | Enabled (`/h2-console`) |
| `test` | `jdbc:h2:mem:fieldifydb_test` | `create-drop` | Disabled | — |
| `prod` | External datasource | `validate` | Disabled | Disabled |

### Inspecting & Resetting the Dev Database
- **H2 Console**: `http://localhost:8081/h2-console`
  - **JDBC URL**: `jdbc:h2:file:./data/fieldifydb`
  - **User**: `sa`
  - **Password**: *(empty)*
- **Safe Reset**: Stop the backend server and delete `./data/fieldifydb.mv.db`. On the next startup, Hibernate recreates the schema and `DataInitializer` + `DemoDataSeeder` repopulate the dataset.

---

## Demo Data & Synthetic Seeding

On startup in `dev` mode, `DataInitializer` and `DemoDataSeeder` automatically and idempotently populate the database without duplicating records on restarts:

### Default Accounts (Password: `123456`)
- **Player**: `joueur@fieldify.tn`
- **Manager**: `gestionnaire@fieldify.tn`
- **Admin**: `admin@fieldify.tn`
- **Synthetic Players**: `demo.player.001@fieldify.tn` … `demo.player.150@fieldify.tn`

### Configuration (`application-dev.properties`)
```properties
app.demo-data.enabled=true
app.demo-data.players=150
app.demo-data.terrains=40
app.demo-data.reservations=10000
app.demo-data.invitations=3000
```

---

## REST API Endpoints

### Authentication (`/api/auth`)
- `POST /api/auth/register` — Register a `PLAYER` account and send an OTP verification email
- `POST /api/auth/send-otp` — Resend a 5-digit OTP code
- `POST /api/auth/verify-otp` — Verify OTP and activate account
- `POST /api/auth/login` — Authenticate and return user profile

### Sports & Terrains (`/api`)
- `GET /api/sports` — List all sports
- `GET /api/terrains` — List active terrains (optional filters: `sport`, `city`, `maxPrice`, `search`)
- `GET /api/terrains/paged` — Paginated active terrains (`page`, `size`, max `100`)
- `GET /api/terrains/{id}` — Terrain details
- `GET /api/terrains/{id}/booked-slots?date=YYYY-MM-DD` — Booked time slots for a terrain/date

### Users (`/api/users`)
- `GET /api/users/players` — List all `PLAYER` users
- `GET /api/users/players/paged` — Paginated `PLAYER` users (`page`, `size`, max `100`)

### Reservations (`/api/reservations`)
*(Requires `X-User-Id` header; `X-User-Email` optional on `/me` to include accepted invitations)*
- `POST /api/reservations` — Create a reservation (with conflict detection)
- `GET /api/reservations/me` — List player's organized & accepted reservations
- `GET /api/reservations/me/paged` — Paginated player's organized reservations (`page`, `size`)
- `PATCH /api/reservations/{id}/cancel` — Cancel a reservation
- `POST /api/reservations/{id}/invite` — Invite a player by email or name

### Invitations (`/api/invitations`)
*(Requires `X-User-Email` header)*
- `GET /api/invitations/me` — List invitations received by the user
- `GET /api/invitations/me/paged` — Paginated invitations (`page`, `size`)
- `PATCH /api/invitations/{id}/respond` — Respond to an invitation (`ACCEPTED` or `DECLINED`)

### Manager (`/api/manager`)
*(Requires `X-User-Id` header of a `MANAGER` user)*
- `GET /api/manager/terrains` — List manager's active terrains
- `POST /api/manager/terrains` — Create a terrain
- `PUT /api/manager/terrains/{id}` — Update a terrain
- `DELETE /api/manager/terrains/{id}` — Soft-delete (deactivate) a terrain
- `GET /api/manager/reservations` — List reservations for manager's terrains
- `GET /api/manager/reservations/paged` — Paginated reservations for manager's terrains (`page`, `size`)
- `PATCH /api/manager/reservations/{id}/status` — Approve or reject (`CONFIRMED` / `REJECTED`)

### File Uploads & Dev Stats
- `POST /api/upload` — Upload terrain images (`multipart/form-data`, `files`)
- `GET /api/dev/demo-data/stats` *(dev profile only)* — Aggregated database counts and status distributions
