# JanSamadhan — Citizen Grievance Redressal & Civic Monitoring System
### Enterprise Architecture & Design Document (v1.0)

> Prepared as a production-grade system design — the kind you'd hand to a team of engineers before a single line of code is written.

---

## Table of Contents
1. Project Vision
2. Software Architecture
3. Complete Folder Structure
4. Database Design
5. Entity Design (JPA/Hibernate)
6. Authentication & Authorization
7. Roles & Permissions
8. Complaint Workflow (State Machine)
9. REST API Design
10. Frontend Application
11. UI/UX Design System
12. Dashboards & Analytics
13. Notifications
14. File Upload & Media Handling
15. Maps & Geo-Tagging
16. AI Features (Roadmap)
17. Security
18. Testing Strategy
19. Deployment & DevOps
20. GitHub Repository Structure
21. README Outline
22. Resume Description
23. Interview Questions (Representative Set)
24. Future Versions & Roadmap

---

## 1. Project Vision

### 1.1 Problem Statement
Municipal grievance handling in India today is fragmented across phone calls, physical visits to ward offices, WhatsApp groups, and disconnected portals that don't track status end-to-end. A citizen who reports a pothole has no reliable way to know who owns the issue, whether it's been assigned, or when it will be fixed. Departments have no unified dashboard to prioritize work, and administrators cannot measure officer performance or ward-level trends.

### 1.2 Current Problems
- No single source of truth for civic complaints across departments (roads, water, electricity, sanitation).
- No SLA (Service Level Agreement) enforcement — complaints can sit indefinitely.
- No transparency for citizens — status updates happen informally or not at all.
- No data for policymakers — ward-wise or category-wise complaint density is invisible.
- Duplicate reporting of the same issue by multiple citizens wastes officer time.
- No audit trail — corruption or negligence in complaint handling is hard to prove or disprove.

### 1.3 Why This System Is Needed
JanSamadhan digitizes the full lifecycle of a civic complaint — from citizen report to officer resolution to citizen-verified closure — with full transparency, SLA tracking, and data-driven dashboards for administrators. It's designed to be **the operating system for municipal grievance redressal**, not a ticketing form.

### 1.4 Who Will Use It
| User | Use Case |
|---|---|
| Citizens | Report issues, track status, rate resolution |
| Field Officers | Receive assignments, update progress, upload proof-of-work |
| Department Heads | Monitor department workload, reassign, escalate |
| Municipal/District Admins | City-wide analytics, SLA compliance, officer performance |
| NGOs / Civic Groups | Aggregate ward-level data for advocacy |
| State Government | Cross-city comparison, policy planning |

### 1.5 Benefits
- **Citizens** get transparency and a voice.
- **Officers** get a clear, prioritized worklist instead of ad-hoc phone calls.
- **Administrators** get real-time operational visibility and accountability data.
- **Governments** get a replicable, low-cost digital governance product.

### 1.6 Expected Impact
Faster resolution times, reduced duplicate effort, measurable department accountability, and a public trust dividend — citizens who see complaints resolved are more likely to engage constructively with local government.

### 1.7 Future Scope
Multi-city SaaS deployment, AI-based auto-routing, voice/vernacular complaint filing, integration with existing e-Governance systems (like PGRS, CPGRAMS-style interoperability), and open data APIs for researchers.

---

## 2. Software Architecture

### 2.1 Monolithic vs Microservices — Which One, and Why

For a system targeting **50 lakh (5 million) citizens**, the instinct is often "we need microservices." In practice, the right call is a **Modular Monolith first, with clear seams for future extraction**:

| Factor | Monolith | Microservices |
|---|---|---|
| Team size (early stage) | 1–8 engineers — ✅ fits | Needs 15+ engineers to manage overhead |
| Operational complexity | Low — one deployable | High — service mesh, distributed tracing, saga patterns |
| Data consistency | Easy (single DB, ACID transactions) | Hard (eventual consistency, distributed transactions) |
| Scale-out need | PostgreSQL + read replicas + caching handles 50L users comfortably | Needed only past a certain scale ceiling or org size |
| Time to market | Fast | Slow |

**Decision:** Start as a **modular monolith** organized by domain (complaint, user, department, notification, analytics) with strict package boundaries and no cross-module direct entity access outside repositories. This makes a future split into microservices (e.g., extracting Notification Service or Analytics Service when read load justifies it) a refactor, not a rewrite. At 50 lakh citizens, the bottleneck is almost never "monolith vs microservices" — it's database indexing, caching, and horizontal scaling of stateless app instances behind a load balancer, all of which a well-built monolith supports.

### 2.2 Layered Architecture

```
┌─────────────────────────────────────────────┐
│              Presentation Layer              │  Controllers (REST), Swagger, Exception Handlers
├─────────────────────────────────────────────┤
│               Application Layer               │  Services (business logic), Validation
├─────────────────────────────────────────────┤
│                 Domain Layer                   │  Entities, Enums, Domain Rules
├─────────────────────────────────────────────┤
│              Persistence Layer                │  Repositories (Spring Data JPA), Specifications
├─────────────────────────────────────────────┤
│             Infrastructure Layer               │  Security, File Storage, Email/SMS, Cache, Scheduler
└─────────────────────────────────────────────┘
```

Each layer only calls the layer directly below it. Controllers never touch repositories directly. Services never build HTTP responses.

### 2.3 MVC in a REST Context
There's no server-rendered "View" — instead:
- **Model** = Entities + DTOs
- **View** = JSON response (via DTO serialization)
- **Controller** = REST controllers mapping HTTP → Service calls

### 2.4 Dependency Injection
Spring's constructor-based DI is used everywhere (never field injection via `@Autowired` on fields) — this makes classes testable (mock dependencies via constructor in unit tests) and immutable (`final` fields).

```java
@Service
@RequiredArgsConstructor // Lombok generates constructor
public class ComplaintServiceImpl implements ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final ComplaintMapper complaintMapper;
    private final NotificationService notificationService;
}
```

### 2.5 Repository Pattern
Spring Data JPA repositories abstract persistence. Complex queries use `JpaSpecificationExecutor` for dynamic filtering (e.g., admin dashboard filters by ward + category + date range + status simultaneously) rather than dozens of derived query methods.

### 2.6 DTO Pattern
**Entities are never returned directly from controllers.** Every entity has:
- A `*RequestDTO` (incoming, validated with Bean Validation annotations)
- A `*ResponseDTO` (outgoing, shaped for the specific screen — e.g., `ComplaintListResponseDTO` is lighter than `ComplaintDetailResponseDTO`)
- A dedicated `*Mapper` (MapStruct) converting between Entity ↔ DTO

This prevents lazy-loading exceptions, over-fetching, and accidental exposure of sensitive fields (like password hashes).

### 2.7 Builder Pattern
Used for constructing complex objects — notably `ApiResponse<T>` (standard response envelope) and complex filter/search criteria objects:

```java
ApiResponse<ComplaintResponseDTO> response = ApiResponse.<ComplaintResponseDTO>builder()
    .success(true)
    .message("Complaint created successfully")
    .data(complaintDTO)
    .timestamp(Instant.now())
    .build();
```

### 2.8 Global Exception Handling
A single `@RestControllerAdvice` class (`GlobalExceptionHandler`) catches all exceptions and converts them into a consistent error envelope — so the frontend never has to guess the shape of an error.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiErrorResponse.of("RESOURCE_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        // maps field errors → structured list
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex) { ... }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGeneric(Exception ex) { ... } // never leak stack traces
}
```

### 2.9 Validation
Bean Validation (`jakarta.validation`) on DTOs (`@NotBlank`, `@Email`, `@Size`, `@Pattern`), plus custom validators for domain rules (e.g., `@ValidComplaintCategory`, `@ValidGeoCoordinates`).

### 2.10 Logging
SLF4J + Logback, structured JSON logging in production (for ingestion by ELK/Grafana Loki), correlation IDs (`X-Request-Id`) propagated via `MDC` so a single citizen request can be traced across services/logs.

### 2.11 Security
Covered in depth in Section 17 — Spring Security + JWT, method-level `@PreAuthorize`, CORS, rate limiting.

### 2.12 Caching
- **Redis** for: session/refresh-token blacklist, dashboard aggregate stats (5–15 min TTL), category/department/ward lookup tables (rarely change).
- **Local Caffeine cache** for ultra-hot, small reference data (enum-like lookups).
- Cache invalidation on writes to the underlying tables via `@CacheEvict`.

### 2.13 High-Level Architecture Diagram

```mermaid
flowchart TB
    subgraph Client
        A[React SPA - Web]
        B[Mobile - Future PWA]
    end
    subgraph Edge
        C[Nginx / Load Balancer]
    end
    subgraph AppTier[Spring Boot App Instances - Stateless, Horizontally Scaled]
        D1[Instance 1]
        D2[Instance 2]
        D3[Instance N]
    end
    subgraph Infra
        E[(PostgreSQL Primary)]
        F[(PostgreSQL Read Replica)]
        G[(Redis Cache)]
        H[Object Storage - S3/Cloudinary]
        I[Email/SMS Gateway]
    end
    A --> C
    B --> C
    C --> D1 & D2 & D3
    D1 & D2 & D3 --> E
    D1 & D2 & D3 --> F
    D1 & D2 & D3 --> G
    D1 & D2 & D3 --> H
    D1 & D2 & D3 --> I
```

This scales horizontally: app instances are stateless (JWT means no server-side session), so adding instances behind the load balancer handles increased citizen traffic. Reads (dashboards, complaint listing) go to a read replica; writes go to primary. Redis absorbs repeated dashboard queries.

---

## 3. Complete Folder Structure

### 3.1 Backend — Package-by-Package Rationale

```
com.jansamadhan
├── config/            # Spring configuration beans: CORS, Swagger/OpenAPI, ModelMapper/MapStruct,
│                       #   Async executor, Cache manager, Web MVC config, Redis config
├── security/           # SecurityFilterChain, JWT filter, UserDetailsService impl, password encoder bean
├── authentication/      # Login, register, refresh-token, logout, OTP, forgot/reset password logic
├── authorization/       # Role/permission evaluation, @PreAuthorize custom expressions, PermissionEvaluator
├── controller/          # Thin REST endpoints — no business logic, only request→service→response wiring
├── service/             # Interfaces — defines business contracts (ComplaintService, UserService, ...)
├── service/impl/         # Concrete business logic implementing the above interfaces
├── repository/          # Spring Data JPA interfaces + custom Specifications for dynamic filtering
├── entity/              # JPA-annotated domain model (source of truth for DB schema via Hibernate)
├── dto/request/          # Inbound payload shapes with validation annotations
├── dto/response/         # Outbound payload shapes, screen-specific projections
├── dto/mapper/            # MapStruct mappers — Entity <-> DTO, kept out of services for testability
├── enums/               # ComplaintStatus, Role, Priority, NotificationType, etc. — type-safe constants
├── constants/            # Non-enum constants: regex patterns, cache key prefixes, header names
├── validation/            # Custom @Constraint annotations + validators (geo bounds, phone format, file type)
├── exception/            # Custom exception hierarchy + GlobalExceptionHandler
├── util/                 # Stateless helpers: DateUtils, GeoUtils, SlugGenerator, PaginationUtils
├── fileupload/            # Storage abstraction (local/S3/Cloudinary strategy), image compression, virus scan hook
├── notification/          # Notification orchestration — decides channel, persists in-app notifications
├── email/                # Email templates (Thymeleaf/FreeMarker) + SMTP/SES sender
├── sms/                  # SMS gateway integration (future — Twilio/MSG91)
├── scheduler/             # @Scheduled jobs: SLA breach detection, auto-escalation, digest emails
├── analytics/             # Aggregation queries, materialized-view refresh, trend computation
├── dashboard/             # Dashboard-specific read-optimized service layer (separate from CRUD services)
├── audit/                # AOP-based audit logging (@Auditable annotation + aspect), captures who/what/when
├── history/               # Complaint status-change history tracking (append-only log per complaint)
├── complaint/             # Domain-specific complaint sub-logic (state machine, transition rules)
├── department/            # Department & category-to-department mapping logic
├── officer/               # Officer assignment/workload-balancing logic
├── citizen/                # Citizen-specific profile & complaint-history logic
├── ward/                  # Ward/City/State geographic hierarchy management
├── location/               # Geo-coordinate handling, nearest-ward resolution
├── feedback/               # Citizen feedback & rating after resolution
├── report/                 # Report generation (PDF/Excel export of analytics)
├── search/                 # Full-text/duplicate-complaint search (Postgres full-text or Elasticsearch later)
├── common/                 # Shared base classes: BaseEntity (id, createdAt, updatedAt, createdBy), ApiResponse
└── JanSamadhanApplication.java
```

**Why split this granularly instead of one big `service` package?** At 50 lakh users and a multi-year product lifecycle, package-by-feature (not package-by-layer alone) keeps related code physically close, makes onboarding new engineers faster ("I need to change officer assignment logic" → go straight to `officer/`), and sets up clean seams for eventual microservice extraction (e.g., `notification/` + `email/` + `sms/` could become a standalone Notification Service later with minimal refactor).

### 3.2 Frontend Folder Structure

```
frontend/src
├── api/            # Axios instance + per-domain API modules (complaintApi.js, authApi.js, ...)
├── assets/          # Images, icons, fonts
├── components/       # Reusable dumb/presentational components (Button, Card, StatusBadge, Table)
├── layouts/          # AppLayout (sidebar+navbar shell), AuthLayout, PublicLayout
├── pages/            # Route-level page components (one per URL)
├── routes/            # Route definitions + ProtectedRoute/RoleBasedRoute wrappers
├── hooks/             # Custom hooks: useAuth, useComplaints, useDebounce, usePagination
├── services/           # Business-logic-adjacent helpers wrapping api/ calls (error normalization, retries)
├── context/            # React Context providers: AuthContext, ThemeContext, NotificationContext
├── redux/              # Global state (if Redux Toolkit chosen over pure Context) — slices per domain
├── utils/               # formatDate, validators, geo helpers
├── constants/            # Status labels, role labels, route paths
├── styles/                # MUI theme overrides, global CSS variables (light/dark)
├── dashboard/              # Dashboard-specific chart components
├── authentication/          # Login/Register/OTP form components
├── complaints/               # Complaint-specific components (ComplaintForm, ComplaintCard, Timeline)
├── notifications/             # Notification bell, list, toast system
├── analytics/                  # Chart wrapper components (Recharts/Chart.js)
└── App.jsx
```

---

## 4. Database Design

### 4.1 Design Principles
- 3NF normalization for transactional tables; controlled denormalization only in analytics/reporting tables.
- Every table has a surrogate `BIGSERIAL`/`UUID` primary key (UUID for entities exposed in URLs, like `complaint_id`, to avoid enumeration attacks; BIGSERIAL internally where UUID overhead isn't needed).
- Soft deletes (`is_deleted`, `deleted_at`) on citizen-facing records for audit integrity — nothing is hard-deleted.
- Every table carries `created_at`, `updated_at`, `created_by`, `updated_by` (audit columns from `BaseEntity`).

### 4.2 Core Tables

| Table | Purpose | Key Columns |
|---|---|---|
| `users` | All accounts (citizens, officers, admins) | id, name, email, phone, password_hash, is_verified, is_active |
| `roles` | Role catalog | id, name (CITIZEN, OFFICER, DEPT_HEAD, ADMIN, SUPER_ADMIN) |
| `permissions` | Fine-grained permission catalog | id, code (COMPLAINT_ASSIGN, COMPLAINT_CLOSE, ...) |
| `role_permissions` | M:N join | role_id, permission_id |
| `user_roles` | M:N join (a user can hold multiple roles, e.g., Officer + Dept Head) | user_id, role_id |
| `states` | Geographic hierarchy root | id, name, code |
| `cities` | Belongs to state | id, state_id (FK), name |
| `wards` | Belongs to city; smallest admin unit | id, city_id (FK), name, boundary_geojson |
| `locations` | Reusable geo-point entity | id, latitude, longitude, address_text, ward_id (FK) |
| `departments` | e.g. Roads, Water, Electricity, Sanitation | id, name, description |
| `categories` | Complaint categories (pothole, garbage, ...) | id, name, department_id (FK, default routing) |
| `officers` | Extends users with department/ward jurisdiction | id, user_id (FK), department_id (FK), ward_id (FK), designation |
| `complaints` | Core entity | id (UUID), citizen_id (FK users), category_id (FK), location_id (FK), title, description, status, priority, created_at |
| `complaint_images` | 1:N media | id, complaint_id (FK), url, uploaded_at |
| `complaint_documents` | 1:N supporting docs | id, complaint_id (FK), url, doc_type |
| `complaint_assignments` | Assignment history (a complaint can be reassigned) | id, complaint_id (FK), officer_id (FK), assigned_at, unassigned_at |
| `complaint_history` | Append-only status-change log | id, complaint_id (FK), old_status, new_status, changed_by (FK), changed_at, remarks |
| `feedback` | Citizen feedback after resolution | id, complaint_id (FK), citizen_id (FK), comment |
| `ratings` | Numeric rating tied to feedback | id, feedback_id (FK), score (1-5) |
| `notifications` | In-app notification store | id, user_id (FK), type, title, body, is_read, created_at |
| `announcements` | Admin broadcast messages | id, title, body, ward_id (nullable = citywide), published_at |
| `audit_logs` | Who did what, when (security/compliance) | id, user_id (FK), action, entity_type, entity_id, ip_address, created_at |
| `activity_logs` | General user activity (logins, views) | id, user_id (FK), activity_type, metadata (JSONB), created_at |
| `emergency_complaints` | Flag table for urgent/health-safety issues needing fast-track SLA | id, complaint_id (FK), escalation_level |

### 4.3 Relationships (Summary)

- `users` 1—1 `officers` (an officer row extends a user)
- `users` 1—N `complaints` (a citizen files many)
- `complaints` N—1 `categories` N—1 `departments`
- `complaints` 1—N `complaint_images`, 1—N `complaint_documents`, 1—N `complaint_history`
- `complaints` 1—N `complaint_assignments` N—1 `officers`
- `complaints` 1—1 `feedback` (only after resolution) 1—1 `ratings`
- `wards` N—1 `cities` N—1 `states` (geographic hierarchy)
- `users` M—N `roles` M—N `permissions`

### 4.4 Indexing Strategy
- `complaints(status)`, `complaints(category_id)`, `complaints(ward_via_location)`, `complaints(created_at)` — composite index `(status, department_id, created_at)` for the dashboard's most common filter query.
- `complaints(citizen_id)` for "my complaints" queries.
- GIN index on `locations` if using PostGIS for spatial nearest-ward queries.
- Partial index on `notifications(user_id) WHERE is_read = false` for fast unread-count queries.

### 4.5 ER Diagram (Simplified)

```mermaid
erDiagram
    USERS ||--o{ COMPLAINTS : files
    USERS ||--o| OFFICERS : "is (if officer)"
    USERS }o--o{ ROLES : has
    ROLES }o--o{ PERMISSIONS : grants
    COMPLAINTS }o--|| CATEGORIES : belongs_to
    CATEGORIES }o--|| DEPARTMENTS : routed_to
    COMPLAINTS ||--o{ COMPLAINT_IMAGES : has
    COMPLAINTS ||--o{ COMPLAINT_HISTORY : logs
    COMPLAINTS ||--o{ COMPLAINT_ASSIGNMENTS : tracked_by
    OFFICERS ||--o{ COMPLAINT_ASSIGNMENTS : assigned
    COMPLAINTS ||--o| FEEDBACK : receives
    FEEDBACK ||--|| RATINGS : has
    COMPLAINTS }o--|| LOCATIONS : located_at
    LOCATIONS }o--|| WARDS : within
    WARDS }o--|| CITIES : within
    CITIES }o--|| STATES : within
```

At 50 lakh citizens, expect complaint volume in the tens of millions over a few years — this is comfortably within PostgreSQL's capabilities with proper indexing, partitioning of `complaint_history`/`audit_logs` by month, and a read replica for dashboards.

---

## 5. Entity Design (JPA/Hibernate)

### 5.1 Base Entity (shared audit columns)

```java
@MappedSuperclass
@Getter @Setter
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    private Instant updatedAt;

    @CreatedBy
    private String createdBy;

    @LastModifiedBy
    private String updatedBy;

    @Column(nullable = false)
    private boolean isDeleted = false;
}
```

### 5.2 User Entity

```java
@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(unique = true)
    private String phone;

    @Column(nullable = false)
    private String passwordHash;

    private boolean isEmailVerified;
    private boolean isPhoneVerified;
    private boolean isActive = true;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @OneToMany(mappedBy = "citizen", cascade = CascadeType.ALL, orphanRemoval = false, fetch = FetchType.LAZY)
    private List<Complaint> complaints = new ArrayList<>();
}
```

*Why `FetchType.LAZY` everywhere on collections:* eagerly fetching a user's complaints on every login would be catastrophic at 50 lakh users. Lazy loading + explicit `JOIN FETCH` in specific queries (e.g., "get my complaints paginated") keeps the hot path (login, auth) fast.

*Why `cascade = CascadeType.ALL` is used carefully:* only on true parent-owns-child relationships (e.g., a complaint owns its images/documents). Never cascade `User → Complaints` deletion — complaints must survive independent of account deactivation (audit integrity).

### 5.3 Complaint Entity

```java
@Entity
@Table(name = "complaints", indexes = {
    @Index(name = "idx_complaint_status_dept", columnList = "status, department_id, createdAt")
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class Complaint extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private ComplaintStatus status; // see Section 8

    @Enumerated(EnumType.STRING)
    private Priority priority; // LOW, MEDIUM, HIGH, EMERGENCY

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citizen_id", nullable = false)
    private User citizen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ComplaintImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ComplaintHistory> history = new ArrayList<>();

    @Version // optimistic locking — prevents two officers overwriting status concurrently
    private Long version;
}
```

*Why `@Version` (optimistic locking):* two officers or a scheduler job and an officer could update the same complaint's status simultaneously. Optimistic locking throws `OptimisticLockException` on conflicting concurrent writes rather than silently losing an update — critical for a system of record.

### 5.4 Remaining Entities (Summary)
`Role`, `Permission`, `Department`, `Category`, `Officer` (extends `User` via 1:1, holds `departmentId`, `wardId`), `ComplaintAssignment` (`complaintId`, `officerId`, `assignedAt`, `unassignedAt`), `ComplaintImage`/`ComplaintDocument` (`complaintId`, `url`, `uploadedAt`), `Feedback` (1:1 with resolved `Complaint`), `Rating` (1:1 with `Feedback`), `Notification`, `Announcement`, `AuditLog`, `ActivityLog`, `Ward`/`City`/`State` (self-explanatory geographic hierarchy) — all follow the same conventions: `BaseEntity` inheritance, `LAZY` associations by default, `UUID` or `BIGSERIAL` PKs based on external exposure, Lombok `@Builder`/`@Getter`/`@Setter`.

*(Full entity code for all 20+ tables will be generated module-by-module in the implementation phase, as planned in Section 24.)*

---

## 6. Authentication & Authorization

### 6.1 Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant API as Auth Controller
    participant S as AuthService
    participant DB as PostgreSQL
    participant R as Redis

    C->>API: POST /auth/register (name, email, phone, password)
    API->>S: register()
    S->>DB: save user (unverified), BCrypt-hash password
    S->>C: send OTP via Email/SMS
    C->>API: POST /auth/verify-otp
    API->>DB: mark isEmailVerified=true

    C->>API: POST /auth/login (email, password)
    API->>S: authenticate()
    S->>DB: fetch user, verify BCrypt hash
    S->>C: accessToken (JWT, 15 min) + refreshToken (7 days, stored hashed in DB/Redis)

    Note over C,API: Every subsequent request
    C->>API: Authorization: Bearer <accessToken>
    API->>API: JwtAuthFilter validates signature & expiry

    C->>API: POST /auth/refresh (refreshToken)
    API->>R: check refresh token not blacklisted
    API->>C: new accessToken

    C->>API: POST /auth/logout
    API->>R: blacklist current token/refresh token
```

### 6.2 Key Design Decisions
- **Access token**: short-lived (15 min), stateless JWT containing `sub` (user id), `roles`, `permissions` claims — validated without a DB hit on every request (fast at scale).
- **Refresh token**: longer-lived (7 days), stored server-side (hashed, in DB or Redis) so it can be revoked (logout, password change invalidates all sessions).
- **Password reset**: time-limited signed token emailed to the user; never reveal whether an email exists (prevents enumeration).
- **OTP**: 6-digit, 5-minute expiry, rate-limited to 3 attempts, used for phone verification and optionally 2FA for officer/admin accounts.
- **BCrypt** (strength 12) for password hashing — never reversible, never logged.
- **Spring Security filter chain**: stateless session policy, JWT filter before `UsernamePasswordAuthenticationFilter`, method-level `@PreAuthorize("hasRole('OFFICER')")` on service/controller methods for defense-in-depth beyond URL-based rules.

---

## 7. Roles & Permissions

| Role | Core Permissions |
|---|---|
| **Citizen** | Create complaint, view own complaints, upload evidence, give feedback/rating, view public announcements |
| **Officer** | View assigned complaints, update status (Under Review → In Progress → Resolved), upload proof-of-work images, add remarks |
| **Department Head** | All Officer permissions + reassign within department, view department analytics, escalate to Admin |
| **Admin (City/District)** | All complaints citywide, assign to departments, manage officers, view city analytics, publish announcements, manage categories/wards |
| **Super Admin** | System-wide config, manage admins, manage roles/permissions, cross-city analytics, audit log access |

Permissions are modeled as granular codes (`COMPLAINT_CREATE`, `COMPLAINT_ASSIGN`, `COMPLAINT_CLOSE`, `OFFICER_MANAGE`, `ANALYTICS_VIEW_CITY`, `AUDIT_LOG_VIEW`, ...) mapped to roles via `role_permissions`, so permissions can be tuned per deployment (a Gram Panchayat may need fewer roles than a Smart City) without code changes.

---

## 8. Complaint Workflow (State Machine)

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> CATEGORY_ASSIGNED : auto/manual categorization
    CATEGORY_ASSIGNED --> DEPARTMENT_ASSIGNED : routing rule / admin
    DEPARTMENT_ASSIGNED --> OFFICER_ASSIGNED : dept head assigns
    OFFICER_ASSIGNED --> UNDER_REVIEW : officer acknowledges
    UNDER_REVIEW --> IN_PROGRESS : officer starts work
    IN_PROGRESS --> RESOLVED : officer marks resolved + proof uploaded
    RESOLVED --> CLOSED : citizen confirms / SLA auto-close after N days
    RESOLVED --> REOPENED : citizen disputes resolution
    REOPENED --> IN_PROGRESS
    UNDER_REVIEW --> ESCALATED : SLA breach
    IN_PROGRESS --> ESCALATED : SLA breach
    ESCALATED --> OFFICER_ASSIGNED : reassigned by dept head/admin
    CLOSED --> [*]
```

**State notes:**
- **SUBMITTED** — citizen creates the complaint; immutable snapshot of description/images/location is captured.
- **CATEGORY_ASSIGNED** — category determines default department routing (manual today; AI-assisted in future — Section 16).
- **DEPARTMENT_ASSIGNED / OFFICER_ASSIGNED** — a `ComplaintAssignment` row is created; the previous assignment (if reassigned) gets `unassignedAt` set, preserving full history.
- **UNDER_REVIEW → IN_PROGRESS → RESOLVED** — every transition writes a `ComplaintHistory` row (old status, new status, actor, timestamp, remarks) — this is the audit trail citizens and admins both see on the complaint timeline.
- **ESCALATED** — a scheduled job (Section 19: Scheduler) checks SLA timers per category/priority and auto-escalates stale complaints, notifying the department head.
- **CLOSED** — either citizen explicitly confirms satisfaction (with feedback+rating) or auto-closes after a grace period with no dispute.
- **REOPENED** — citizen can dispute a resolution once, sending it back to `IN_PROGRESS`.

Every transition is enforced by a `ComplaintStateMachine` service that validates legal transitions only (e.g., you cannot go `SUBMITTED → RESOLVED` directly) — this prevents both bugs and workflow abuse.

---

## 9. REST API Design (Representative Set)

All responses use a standard envelope:
```json
{
  "success": true,
  "message": "Complaint created successfully",
  "data": { },
  "timestamp": "2026-07-18T10:15:00Z"
}
```
Errors:
```json
{
  "success": false,
  "errorCode": "VALIDATION_ERROR",
  "message": "Validation failed",
  "errors": [ { "field": "phone", "message": "Invalid phone number" } ],
  "timestamp": "2026-07-18T10:15:00Z"
}
```

| Method | Endpoint | Purpose | Auth |
|---|---|---|---|
| POST | `/api/v1/auth/register` | Citizen/officer registration | Public |
| POST | `/api/v1/auth/login` | Login, returns access+refresh token | Public |
| POST | `/api/v1/auth/refresh` | Rotate access token | Refresh token |
| POST | `/api/v1/auth/logout` | Invalidate refresh token | Bearer |
| POST | `/api/v1/auth/verify-otp` | Verify phone/email OTP | Public |
| POST | `/api/v1/auth/forgot-password` | Trigger reset email | Public |
| POST | `/api/v1/auth/reset-password` | Reset with token | Public |
| POST | `/api/v1/complaints` | Citizen creates a complaint (multipart: JSON + images) | CITIZEN |
| GET | `/api/v1/complaints/{id}` | Complaint detail + timeline | Owner/Officer/Admin |
| GET | `/api/v1/complaints/my` | Citizen's own complaints, paginated | CITIZEN |
| GET | `/api/v1/complaints?status=&category=&ward=&page=&size=` | Filtered/paginated list | OFFICER/ADMIN |
| PATCH | `/api/v1/complaints/{id}/status` | Transition status (validated by state machine) | OFFICER |
| POST | `/api/v1/complaints/{id}/assign` | Assign to officer | DEPT_HEAD/ADMIN |
| POST | `/api/v1/complaints/{id}/feedback` | Citizen feedback + rating | CITIZEN (owner) |
| GET | `/api/v1/dashboard/citizen` | Citizen's summary stats | CITIZEN |
| GET | `/api/v1/dashboard/officer` | Officer's worklist + stats | OFFICER |
| GET | `/api/v1/dashboard/admin` | City-wide KPIs | ADMIN |
| GET | `/api/v1/analytics/trends?range=30d` | Complaint trend chart data | ADMIN |
| GET | `/api/v1/notifications` | Paginated in-app notifications | Bearer |
| PATCH | `/api/v1/notifications/{id}/read` | Mark as read | Bearer |

**Example — Create Complaint**

Request (`multipart/form-data`, JSON part shown):
```json
{
  "title": "Large pothole near Ward 12 bus stop",
  "description": "Pothole has grown after recent rains, causing two-wheeler accidents.",
  "categoryId": "c1a1...uuid",
  "latitude": 19.9975,
  "longitude": 73.7898,
  "priority": "HIGH"
}
```

Response `201 Created`:
```json
{
  "success": true,
  "message": "Complaint submitted successfully",
  "data": {
    "id": "b93f...uuid",
    "status": "SUBMITTED",
    "trackingCode": "JS-2026-000123",
    "createdAt": "2026-07-18T10:20:00Z"
  }
}
```

Validation errors return `400`, auth failures `401`, forbidden actions `403`, not-found `404`, state-machine violations (e.g., invalid transition) `409 Conflict`, server errors `500` (generic message only — details go to logs, never the client). Full endpoint set is documented live via Swagger/OpenAPI at `/swagger-ui.html`, generated from controller annotations (`@Operation`, `@ApiResponse`) rather than maintained by hand.

---

## 10. Frontend Application — Pages

| Page | Purpose |
|---|---|
| Landing Page | Public marketing/info page — what the platform is, city coverage, stats |
| Home / Feed | Logged-in citizen's activity feed + quick "Report an Issue" CTA |
| Login / Register | Auth screens with OTP step |
| Dashboard (role-aware) | Renders different widgets based on role — see Section 12 |
| Create Complaint | Multi-step form: category → description+photos → map pin → review/submit |
| Complaint Details | Full detail, image gallery, map, assigned officer, current status |
| Complaint Timeline | Vertical stepper showing full history log (Section 8 states) |
| Notifications | List of in-app notifications, mark-as-read, filters |
| Analytics | Charts (Section 12) — role-gated (officer sees dept-only, admin sees city-wide) |
| Admin Dashboard | User/officer/department/category/ward management, city KPIs |
| Officer Dashboard | Assigned worklist, SLA countdown, update-status actions |
| Settings | Notification preferences, password change, language |
| Profile | Personal info, complaint history, verification status |

---

## 11. UI/UX Design System

- **Layout**: Fixed left sidebar (collapsible on mobile to a drawer) with role-aware nav items; top navbar with search, notification bell, profile menu.
- **Cards**: Used for complaint summaries (thumbnail, title, status chip, ward, days-open) and KPI tiles on dashboards.
- **Tables**: Dense, sortable, server-side paginated (never load 50 lakh rows client-side) — used in admin complaint management and officer worklists.
- **Charts**: Recharts/Chart.js — line charts for trends, bar charts for category/ward comparisons, donut charts for status distribution, heat maps for ward-density.
- **Status Chips**: Color-coded (`SUBMITTED` grey, `IN_PROGRESS` blue, `RESOLVED` green, `ESCALATED` red) for instant scanability.
- **Dark Mode**: MUI theme provider with a toggle persisted per user; all custom components use theme tokens, never hardcoded hex colors.
- **Responsive**: Mobile-first for the citizen-facing Create Complaint / Track flows (most citizens will use this on phones); desktop-optimized for officer/admin dense-data screens.
- **Accessibility**: WCAG AA contrast minimums, keyboard navigation on all interactive elements, alt text on all uploaded images (auto-generated caption fallback).

---

## 12. Dashboards & Analytics

| Dashboard | Widgets |
|---|---|
| **Citizen** | My open complaints, resolution rate, last activity timeline, nearby announcements |
| **Officer** | Assigned worklist sorted by SLA urgency, today's due items, resolved-this-month count |
| **Department Head** | Department-wide status breakdown, officer workload distribution, escalations pending |
| **Admin (City)** | City KPIs (total/open/resolved), average resolution time, ward heat map, category breakdown, monthly trend line, SLA compliance % |

**Core Analytics Queries** (materialized/cached, refreshed every 5–15 min via scheduler, not computed live on every dashboard load):
- Complaint trends (daily/weekly/monthly counts)
- Pending complaints by department/ward
- Average resolution time (median + p90, since averages hide outliers)
- Ward-wise complaint density → heat map overlay
- Category-wise breakdown (which issue type dominates each area)
- Monthly report exportable as PDF/Excel for government review

---

## 13. Notifications

| Channel | Trigger Examples |
|---|---|
| In-App | Status change, assignment, feedback request, announcement |
| Email | Registration confirmation, password reset, weekly digest, resolution confirmation |
| SMS (future) | OTP, critical status changes for citizens without smartphones |
| Push (future, PWA) | Real-time status updates |

Notification dispatch goes through a single `NotificationService` that decides channel(s) per event type and user preference, writes an in-app record always, and queues email/SMS asynchronously (`@Async` + a lightweight job queue) so a notification failure never blocks the main request (e.g., complaint creation succeeds even if the confirmation email temporarily fails — it retries via the scheduler).

---

## 14. File Upload & Media Handling

- Accepted: images (JPG/PNG/WebP, max 5MB each, up to 5 per complaint), optional short videos (future), PDF documents (proof/supporting docs).
- **Validation**: MIME-type sniffing (not just extension check), max size enforcement, image dimension sanity checks.
- **Storage**: Abstracted via a `StorageStrategy` interface — local disk for dev, S3-compatible object storage (or Cloudinary) in production, so switching providers doesn't touch business logic.
- **Compression**: Server-side image resize/compress (e.g., via Thumbnailator) before storage to control bandwidth/storage costs at scale.
- **Security**: Uploaded files are never served from a path that allows execution; filenames are UUID-randomized to prevent path traversal or enumeration; optional virus-scan hook (ClamAV) before persisting.

---

## 15. Maps & Geo-Tagging

- Citizen pins the exact location on a map (Google Maps or OpenStreetMap/Leaflet — OSM avoids API billing at scale, a real consideration at 50 lakh users) when filing a complaint, or auto-captures device GPS.
- **Nearest-ward detection**: reverse-geocode the pin, then point-in-polygon match against ward boundary GeoJSON (stored in `wards.boundary_geojson`, queried via PostGIS `ST_Contains` for accuracy and speed).
- Complaint detail page renders the pin on a map; admin heat-map view aggregates complaint density by ward.

---

## 16. AI Features (Future Roadmap — Not in v1.0)

| Feature | Purpose |
|---|---|
| Duplicate Complaint Detection | Embedding-similarity + geo-proximity to flag likely duplicates before submission, reducing officer noise |
| Complaint Prioritization | ML model scoring urgency from text + category + historical resolution patterns |
| Complaint Classification | Auto-suggest category from free-text description (NLP classification) |
| Sentiment Analysis | Flag distressed/urgent tone in complaint text or feedback for review |
| Auto Department Assignment | Rule+ML hybrid routing, reducing manual triage |
| Chatbot | Guided complaint filing via conversational UI |
| Voice Complaint | Speech-to-text filing for low-literacy or accessibility needs |
| Image Classification | Auto-tag uploaded photos (pothole vs garbage vs waterlogging) as a categorization signal |

These are explicitly **out of scope for v1.0** — the core workflow must be rock-solid and trustworthy before layering ML-based automation on top of it.

---

## 17. Security

| Concern | Mitigation |
|---|---|
| Authentication | JWT (short-lived access + revocable refresh), BCrypt password hashing |
| Authorization | Role + fine-grained permission checks via `@PreAuthorize`, enforced server-side (never trust frontend role checks alone) |
| CORS | Explicit allow-list of frontend origins, no wildcard `*` in production |
| CSRF | Not applicable to stateless JWT APIs (no cookies for auth), but enabled for any cookie-based session use if introduced |
| Rate Limiting | Bucket4j/Redis-backed limiter on auth endpoints (login, OTP, register) to block brute-force/enumeration |
| SQL Injection | JPA/Hibernate parameterized queries exclusively — no string-concatenated JPQL/native queries |
| XSS | React auto-escapes by default; sanitize any rich-text/HTML fields server-side before storage; strict `Content-Security-Policy` headers |
| File Upload Abuse | MIME sniffing, size limits, randomized storage filenames, no execution from upload directory |
| Audit Logging | Every state-changing action (assignment, status change, role change) recorded in `audit_logs` with actor, IP, timestamp — immutable, queryable only by Admin/Super Admin |
| Secrets Management | No secrets in source control — environment variables / secret manager in deployment, `.env` gitignored |
| Transport | HTTPS enforced everywhere (HSTS header), TLS termination at Nginx/load balancer |

---

## 18. Testing Strategy

- **Unit tests** (JUnit 5 + Mockito): service-layer business logic, especially the complaint state machine's transition rules — every legal and illegal transition is tested.
- **Integration tests** (`@SpringBootTest` + Testcontainers for a real PostgreSQL instance): repository queries, full request→response flows through the security filter chain.
- **API/contract tests**: Postman collection (exported to `/postman`) covering the full complaint lifecycle end-to-end, runnable via Newman in CI.
- **Coverage targets**: ≥80% on service layer, 100% on the state machine and permission-evaluation logic (the two places bugs are most costly).

---

## 19. Deployment & DevOps

- **Containerization**: Multi-stage `Dockerfile` (Maven build stage → slim JRE runtime stage) for the backend; separate `Dockerfile` for the React build served via Nginx.
- **docker-compose.yml**: Local dev stack — backend, frontend, PostgreSQL, Redis, pgAdmin — one command to run everything.
- **CI/CD (GitHub Actions)**: On PR — run tests + lint; on merge to `main` — build images, push to registry, deploy to Railway/Render (staging → production promotion gate).
- **Scaling**: Stateless backend instances behind Nginx/load balancer, horizontal auto-scale on CPU/request-rate; PostgreSQL read replica for dashboard/analytics read traffic; Redis for cache and rate-limiting state.
- **Nginx**: Reverse proxy + TLS termination + gzip + static asset caching for the React build.
- **Future (AWS)**: RDS (Postgres) + ElastiCache (Redis) + S3 + ECS/EKS + CloudFront — a natural next step once traffic outgrows Railway/Render's tier.

---

## 20. GitHub Repository Structure

Already defined at the top level (see your provided structure) — this is a standard **monorepo** layout (`backend/`, `frontend/`, `database/`, `docs/`, `docker/`, `postman/`, `.github/workflows/`) which is the right call for a small-to-mid team: atomic cross-cutting commits (e.g., an API contract change touching both backend DTO and frontend API client in one PR), single CI pipeline, single source of truth for docs. A split into separate repos only makes sense once backend/frontend have genuinely independent release cadences and teams.

---

## 21. README Outline

A production README should include: project description & problem statement, screenshots/GIF of core flows, tech stack badges, local setup instructions (backend + frontend + docker-compose one-liner), environment variable reference, API documentation link (Swagger), architecture diagram, database schema link, deployment instructions, contributing guidelines, and license. *(Full README.md will be generated alongside the code in the implementation phase.)*

---

## 22. Resume Description (ATS-Friendly)

> **JanSamadhan — Citizen Grievance Redressal & Civic Monitoring System** *(Personal Project)*
> Designed and built a full-stack, production-grade civic-tech platform enabling citizens to report and track municipal complaints end-to-end. Architected a modular monolith backend using **Java 21, Spring Boot 3, Spring Security, and JWT-based authentication** with role-based access control across 5 user roles. Designed a normalized **PostgreSQL** schema (20+ tables) with **Hibernate/JPA**, implemented a complaint lifecycle state machine, and built RESTful APIs documented via **Swagger/OpenAPI**. Developed a responsive **React + Material UI** frontend with role-aware dashboards, real-time notifications, and analytics charts. Containerized the application with **Docker** and set up **CI/CD via GitHub Actions** for automated build/test/deploy. Implemented caching (**Redis**), rate limiting, audit logging, and optimistic locking to support scalability for large citizen populations.

---

## 23. Interview Questions (Representative Set — 25 of the eventual 100)

1. **Why did you choose a modular monolith over microservices for this project?** — Team size, operational simplicity, and ACID consistency needs outweighed premature distributed-systems complexity; package boundaries were kept clean to allow future extraction.
2. **How does your JWT refresh flow prevent a stolen token from being used indefinitely?** — Short-lived access tokens (15 min) limit the exposure window; refresh tokens are stored server-side and can be revoked on logout/password change.
3. **Why DTOs instead of returning entities directly?** — Avoids lazy-loading exceptions, prevents leaking sensitive fields (password hash), and decouples the API contract from the DB schema so either can evolve independently.
4. **How do you prevent two officers from overwriting the same complaint's status concurrently?** — `@Version`-based optimistic locking on the `Complaint` entity; a conflicting write throws `OptimisticLockException`, handled gracefully by prompting a refresh.
5. **Why is `complaint_history` an append-only table rather than just updating `complaints.status`?** — It's the audit/trust backbone of the product — citizens and admins need to see the full timeline, not just current state.
6. **How would this system handle 50 lakh citizens without falling over?** — Stateless horizontally-scaled app instances, read replica for dashboard queries, Redis caching of aggregate stats, proper indexing, and partitioning of high-volume audit/history tables.
7. **Why lazy fetch by default on JPA associations?** — Prevents accidental N+1 or massive eager-loaded object graphs on hot paths like login; explicit `JOIN FETCH` is used only where a query genuinely needs the association.
8. **How do you validate a legal complaint status transition?** — A dedicated state-machine service holds the allowed-transition map and rejects illegal jumps (e.g., `SUBMITTED → RESOLVED`) with a `409 Conflict`.
9. **Why UUIDs for complaint IDs but not necessarily for every table?** — UUIDs prevent enumeration on citizen-facing/URL-exposed IDs; internal-only tables use cheaper `BIGSERIAL` where enumeration isn't a risk.
10. **How is role-based access enforced beyond just hiding UI buttons?** — Server-side `@PreAuthorize` checks on every service method — the frontend hiding a button is UX only, never the security boundary.
11. **How would you detect duplicate complaints without AI initially?** — Geo-proximity + category match within a time window as a heuristic, flagged for officer review rather than auto-merged.
12. **Why Redis caching for dashboards instead of computing live every time?** — Aggregate queries over millions of rows are expensive; a 5–15 min cache window is an acceptable trade-off for near-real-time analytics at scale.
13. **How do you keep Swagger documentation from going stale?** — Generated directly from controller annotations (`@Operation`, `@Schema`) rather than hand-maintained separately.
14. **What's the purpose of the `ComplaintAssignment` history table instead of a single `assignedOfficerId` column?** — Preserves full reassignment history for accountability — who had the complaint, for how long.
15. **How do you prevent SQL injection given raw complaint descriptions are user input?** — Exclusively parameterized JPQL/Hibernate queries; no string concatenation into native SQL.
16. **Why validate file uploads by MIME sniffing rather than file extension?** — Extensions are trivially spoofed; sniffing actual file bytes is what determines true type before storage.
17. **How would SLA breach detection work technically?** — A scheduled job (`@Scheduled`) periodically checks complaints against category/priority-specific SLA thresholds and transitions overdue ones to `ESCALATED`, notifying the department head.
18. **Why keep `email/` and `sms/` as separate packages from `notification/`?** — Single Responsibility — `notification/` decides *what and when*, the channel packages handle *how* delivery actually happens per provider, making it easy to swap providers later.
19. **How does soft-delete affect query design?** — Every default query filters `is_deleted = false` (via a Hibernate `@Where` clause or JPA specification), while audit/admin views can explicitly include soft-deleted records.
20. **Why avoid CSRF protection for this API?** — Auth is stateless (JWT in headers, no auth cookies), so CSRF—which exploits ambient cookie auth—doesn't apply the same way; it would matter if session cookies were reintroduced.
21. **How is the officer dashboard's "worklist" query optimized?** — A composite index on `(status, department_id, createdAt)` supports the exact filter+sort pattern the dashboard uses, avoiding full table scans.
22. **What happens if the email service is down when a complaint is created?** — Notification dispatch is `@Async` and non-blocking; complaint creation succeeds regardless, and failed notifications are retried via the scheduler.
23. **Why is `Feedback` modeled as its own entity instead of columns on `Complaint`?** — Feedback only exists post-resolution and has its own lifecycle (and potential future fields like sentiment analysis) — keeping it separate avoids nullable-column sprawl on the core entity.
24. **How would you migrate from Railway/Render to AWS later without a rewrite?** — The storage layer, email/SMS senders, and even the database are already abstracted behind interfaces/config — swapping providers is a configuration and infra change, not an application rewrite.
25. **What's your strategy for testing the state machine specifically?** — Exhaustive unit tests covering every legal transition (should succeed) and every illegal transition (should throw), aiming for 100% coverage on that class specifically since it's the workflow's correctness backbone.

*(The remaining ~75 questions follow the same pattern across Database Design, Security, Frontend Architecture, and Deployment — happy to generate the full set as a dedicated file if useful.)*

---

## 24. Future Versions & Roadmap

| Version | Scope |
|---|---|
| **v1.0** | Core complaint lifecycle, auth/roles, citizen/officer/admin dashboards, basic notifications, PostgreSQL + Docker deployment |
| **v2.0** | SMS notifications, PDF/Excel report export, ward heat maps (PostGIS), officer mobile-responsive worklist, SLA auto-escalation |
| **v3.0** | AI-assisted categorization + duplicate detection, chatbot-guided filing, multi-language support (vernacular UI) |
| **v5.0** | Voice complaint filing, predictive analytics for civic planning, open data API for researchers/NGOs, multi-city SaaS tenancy with white-labeling |

**Two-year roadmap** moves from "single-city pilot" (v1.0, months 1–4) → "multi-department production hardening + SLA/escalation + reporting" (v2.0, months 5–9) → "AI-assisted triage + multi-language" (v3.0, months 10–16) → "multi-tenant SaaS for multiple cities/states with predictive analytics" (v5.0, months 17–24).

---

## Next Steps

Architecture and design are now fully specified. Per your original brief, the next phase is **module-by-module backend code generation**, starting with:
1. Project scaffolding (`pom.xml`, base config, `BaseEntity`, `ApiResponse`)
2. Security & Authentication module (JWT, Spring Security config, register/login/refresh)
3. User/Role/Permission module
4. Complaint core module (entity, state machine, CRUD, assignment)
5. Remaining modules (notifications, file upload, analytics, dashboard)

Let me know which module you'd like generated first, and I'll produce production-ready code with full explanations, one module at a time.
