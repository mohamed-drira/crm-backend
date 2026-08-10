# CRM Backend — Gestion des Employés, RH, Paie, Honoraires, Factures & Contacts

Spring Boot REST API implementing the CDC (Cahier des Charges) provided.

> **Note on versions**: the CDC specifies Spring Boot 4.x / Angular 20. Spring Boot 4.x is not
> yet GA, so this project targets **Spring Boot 3.3.x** (current stable, same API surface for
> everything used here). Bump the parent version in `pom.xml` once 4.x ships — no code changes
> should be required for the patterns used in this codebase.

## 1. Architecture

```
com.crm.crmapp
├── CrmApplication.java        # entry point, bootstraps roles + SUPER_ADMIN on first launch
├── config/
│   ├── SecurityConfig.java     # stateless JWT security chain, RBAC via @PreAuthorize
│   └── OpenApiConfig.java      # Swagger/OpenAPI bearer-auth config
├── security/
│   ├── JwtUtil.java             # token generation/parsing (jjwt)
│   ├── JwtAuthFilter.java       # OncePerRequestFilter reading the Bearer token
│   ├── CustomUserDetails.java   # adapts User entity -> Spring Security UserDetails
│   └── CustomUserDetailsService.java
├── entity/                     # JPA entities (see data model below)
│   └── enums/                  # RoleName, LeaveStatus, InvoiceStatus, ContactType, InteractionType
├── repository/                 # Spring Data JPA repositories, one per aggregate
├── dto/
│   ├── request/                 # validated inbound payloads (Bean Validation annotations)
│   └── response/                 # outbound payloads (never expose entities directly)
├── service/                     # interfaces (contract) ...
│   └── impl/                    # ... and their implementations (business rules live here)
├── controller/                  # REST controllers, thin — delegate to services
├── exception/                    # ResourceNotFoundException, BusinessRuleException, @RestControllerAdvice
└── mapper/                       # (reserved for MapStruct if the manual toResponse() mappers grow)
```

### Data model (matches CDC annex 9.1)
`User` – `Role` – `Department` – `Employee` – `LeaveRequest` – `Payroll` – `Fee` – `Invoice` – `Contact` – `Interaction`

- **User** carries authentication (`username`, `password`, `Role`) and optionally links 1‑1 to an `Employee`.
- **Role** is a simple lookup entity (`SUPER_ADMIN`, `ADMIN`, `EMPLOYEE`, `CLIENT`) matching CDC §3.
- **Employee**, **Department**: HR core (CDC §4.1).
- **LeaveRequest**: congés with a `PENDING/APPROVED/REJECTED` workflow (CDC §4.2).
- **Payroll**: monthly payslip, net salary computed from base salary + bonuses + overtime − deductions (CDC §4.3).
- **Fee**: honoraires/timesheet billing per employee, optionally tied to a client `Contact` (CDC §4.4).
- **Invoice**: auto-numbered (`INV-YYYY-00001`), status lifecycle `DRAFT → SENT → PAID/OVERDUE/CANCELLED` (CDC §4.5).
- **Contact** / **Interaction**: CRM core — clients/prospects/suppliers and their interaction history (CDC §4.6).

### Security (CDC §5.4)
- Stateless **JWT** auth (`/api/auth/login` issues the token).
- **RBAC** enforced with `@PreAuthorize` at the controller layer, matching the 4 actors in CDC §3
  (e.g. only `SUPER_ADMIN`/`ADMIN` can create employees or generate payroll; any authenticated
  employee can create a leave request for themselves).
- Passwords hashed with **BCrypt**.
- On first boot, a `SUPER_ADMIN` user is auto-created (`superadmin` / `ChangeMe123!`) per CDC §6.1,
  flagged `mustChangePassword = true`.

## 2. Running locally

```bash
# 1. Start MySQL and create a database named crm_db (or let the app create it — see application.properties)
# 2. Set environment variables (or edit src/main/resources/application.properties directly)
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=$(openssl rand -base64 32)

# 3. Run
mvn spring-boot:run
```

Swagger UI: `http://localhost:8080/swagger-ui.html`

## 3. Running the tests

```bash
mvn test
```

Test suite included (H2 in-memory DB, profile `test`):
- **Unit tests** (JUnit 5 + Mockito) for `EmployeeServiceImpl`, `LeaveRequestServiceImpl`,
  `PayrollServiceImpl` — covering happy paths, validation errors, and business-rule violations
  (duplicate email, invalid date range, duplicate payroll, net-salary calculation).
- **Repository test** (`@DataJpaTest`) for `EmployeeRepository` — search, email lookup, department filter.
- **Integration test** (`@SpringBootTest` + `MockMvc`) for `EmployeeController` — full stack through
  Spring Security, covering 201/400/401/403 outcomes with `@WithMockUser`.

## 4. Extending the pattern

Every module (`LeaveRequest`, `Payroll`, `Fee`, `Invoice`, `Contact`, `Interaction`) follows the
same layered pattern as `Employee`: `Entity → Repository → Service (+ Impl) → DTOs → Controller`.
To add a new module (e.g. "Recruitment" from CDC §4.2), replicate that same five-file pattern.

## 5. Not yet implemented (flagged for the next sprint, per CDC §8 planning)
- Refresh tokens (CDC §5.4 mentions JWT *with* refresh tokens — only access tokens are wired up here).
- File uploads for employee documents (CV, diplomas) — CDC §4.1.
- PDF generation for payslips/invoices — CDC §4.3/§4.5 (structure is ready; wire in a PDF lib e.g. OpenPDF).
- CSV/Excel import-export for contacts — CDC §4.6.
- Flyway/Liquibase migration scripts (currently `ddl-auto=update` for simplicity — swap in migrations before production).
