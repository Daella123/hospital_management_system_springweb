# Hospital Management System

A production-style **Spring Boot** backend for managing the core operations of a hospital.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.x |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Validation | Jakarta Bean Validation |
| AOP | Spring AOP (AspectJ) |
| API Docs | Springdoc OpenAPI 3 / Swagger UI |
| GraphQL | Spring for GraphQL |
| Build | Maven |

---

## Package Structure

```
com.daella.hospital_management_system
├── aspect/          # AOP logging and performance monitoring
├── config/          # Swagger/OpenAPI configuration
├── controller/      # REST controllers (thin layer)
├── dto/
│   ├── request/     # Validated input DTOs
│   └── response/    # Output DTOs + ApiResponse<T> wrapper
├── entity/          # JPA entities
├── enums/           # AppointmentStatus, Gender, BloodType, InventoryCategory
├── exception/       # Custom exceptions + GlobalExceptionHandler
├── graphql/         # GraphQL resolvers
├── repository/      # Spring Data JPA repositories
└── service/
    ├── *.java       # Service interfaces
    └── impl/        # Service implementations
```

---

## Database Setup (PostgreSQL)

1. Install and start **PostgreSQL 15+**
2. Create the development database:

```sql
CREATE DATABASE hospital_db_dev;
```

3. Make sure your PostgreSQL user has rights to the database. Default credentials used in `application-dev.yml`:

```
username: postgres
password: postgres
```

Update `application-dev.yml` if you use different credentials.

---

## Running the Application

### Development Mode (default)

```bash
./mvnw spring-boot:run
```

The app starts on **http://localhost:8080** with the `dev` profile active.

### Specific Profile

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

### Production — Environment Variables

For the `prod` profile, supply:

```bash
DB_URL=jdbc:postgresql://host:5432/hospital_db_prod
DB_USERNAME=your_user
DB_PASSWORD=your_password
SERVER_PORT=8080
```

---

## Testing REST with Swagger UI

1. Start the application
2. Navigate to: **http://localhost:8080/swagger-ui.html**
3. All endpoints are grouped by tag:
    - **Patients** — `/api/v1/patients`
    - **Doctors** — `/api/v1/doctors`
    - **Departments** — `/api/v1/departments`
    - **Appointments** — `/api/v1/appointments`
    - **Prescriptions** — `/api/v1/prescriptions`
    - **Patient Feedback** — `/api/v1/feedbacks`
    - **Medical Inventory** — `/api/v1/inventory`

### Sample REST Flow

```
1. POST /api/v1/departments       → create "Cardiology"
2. POST /api/v1/doctors           → create Dr. Smith (departmentId from step 1)
3. POST /api/v1/patients          → register patient John Doe
4. POST /api/v1/appointments      → schedule appointment (patientId + doctorId from above)
5. PATCH /api/v1/appointments/1/status?status=CONFIRMED
6. POST /api/v1/prescriptions     → issue prescription for the appointment
7. GET  /api/v1/prescriptions/patient/1 → view all prescriptions for patient
```

---

## Testing GraphQL with GraphiQL

Navigate to: **http://localhost:8080/graphiql** (only enabled in `dev` profile)

### Sample Queries

**Get a patient:**
```graphql
query {
  getPatient(id: 1) {
    id
    firstName
    lastName
    email
    bloodType
  }
}
```

**List all departments:**
```graphql
query {
  getAllDepartments {
    id
    name
    doctorCount
  }
}
```

**Get appointments for a doctor:**
```graphql
query {
  getAppointmentsByDoctor(doctorId: 1, page: 0, size: 5) {
    content {
      id
      patientFullName
      appointmentDateTime
      status
    }
    totalElements
    totalPages
  }
}
```

### Sample Mutations

**Create a patient:**
```graphql
mutation {
  createPatient(input: {
    firstName: "Jane"
    lastName: "Doe"
    email: "jane.doe@email.com"
    phone: "+1234567890"
    gender: "FEMALE"
    bloodType: "A_POSITIVE"
  }) {
    id
    firstName
    lastName
    email
  }
}
```

**Create an appointment:**
```graphql
mutation {
  createAppointment(input: {
    patientId: "1"
    doctorId: "1"
    appointmentDateTime: "2026-05-15T10:00:00"
    reason: "Annual check-up"
  }) {
    id
    status
    patientFullName
    doctorFullName
  }
}
```

**Cancel an appointment:**
```graphql
mutation {
  cancelAppointment(id: 1)
}
```

---

## Key Features Summary

### Validation
- All request DTOs use Jakarta Bean Validation (`@NotBlank`, `@Email`, `@Future`, `@Min/@Max`, etc.)
- Nested validation cascades to prescription items via `@Valid`
- Validation errors return HTTP 400 with a `validationErrors` map per field

### Exception Handling
| Exception | HTTP Status | When |
|---|---|---|
| `ResourceNotFoundException` | 404 | Entity not found |
| `DuplicateResourceException` | 409 | Duplicate email, license, SKU |
| `InvalidOperationException` | 400 | Business rule violations |
| Validation errors | 400 | DTO field validation failures |
| Generic exceptions | 500 | Unexpected errors |

### Pagination & Sorting
All list endpoints support:
- `?page=0&size=10` — pagination
- `?sortBy=lastName&direction=asc` — sorting
- `?query=john` — name-based search (patients, doctors)

### AOP Monitoring
- Every service method logs entry and exit
- Execution time is measured; methods taking > 500ms trigger a `WARN` log
- Exception details are logged at `ERROR` level without exposing sensitive data

### Business Rules
- Cannot create an appointment for a non-existing patient or doctor
- Doctor must belong to a valid department
- Cannot schedule two appointments at the same time for the same doctor
- Cannot cancel a `COMPLETED` appointment
- Cannot change status of a `CANCELLED` appointment
- Prescription can only be issued for `CONFIRMED` or `COMPLETED` appointments
- Cannot delete a department that still has doctors assigned
- Stock cannot go below zero

---

## API Response Format

Every endpoint returns:

```json
{
  "status": "SUCCESS",
  "message": "Patient registered successfully",
  "data": { ... },
  "timestamp": "2026-04-17T12:00:00"
}
```

Error responses:

```json
{
  "httpStatus": 400,
  "error": "Validation Failed",
  "message": "One or more fields are invalid",
  "timestamp": "2026-04-17T12:00:00",
  "validationErrors": {
    "email": "Email must be a valid format",
    "firstName": "First name is required"
  }
}
```
