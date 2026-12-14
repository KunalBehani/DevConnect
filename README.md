# DevConnect
# DevConnect API — Group B (Lab 01)

Spring Boot REST API for the **Developer** and **Project** modules with layered architecture (`Controller -> Service -> Mapper -> Repository -> JPA/PostgreSQL`) and DTO contracts at all API boundaries.

- **Group:** Group B (`DevConnectGroupB`)
- **Tech Stack:** Java 17+, Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA, PostgreSQL

---

## 1. Setup & Local Database Instructions

1. **Create the local PostgreSQL database and user:**
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'your_password';
   CREATE DATABASE "devconnectB" OWNER devconnect_b;
   GRANT ALL PRIVILEGES ON DATABASE "devconnectB" TO devconnect_b;
   ```
2. **Configure credentials locally (never commit passwords):**
   - Option A — environment variables:
     ```bash
     export DB_URL=jdbc:postgresql://localhost:5432/devconnectB
     export DB_USERNAME=devconnect_b
     export DB_PASSWORD=your_password
     ```
   - Option B — copy [src/main/resources/application-local.properties.example](src/main/resources/application-local.properties.example) to `src/main/resources/application-local.properties` (ignored by `.gitignore`), fill in your local password, and run with `--spring.profiles.active=local`.
3. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

---

## 2. Endpoint List

### Health
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/health` | Basic liveness check |
| `GET` | `/api/v1/status` | Service status JSON |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Success / Error Statuses |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full update developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update developer | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200 OK`, `204 No Content`, `400 Bad Request` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Success / Error Statuses |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project | `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK`, `204 No Content` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full update project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by owner/member skill | `200 OK`, `204 No Content`, `400 Bad Request` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned or joined by developer | `200 OK`, `204 No Content`, `404 Not Found` |

---

## 3. Request & Response DTO Contracts

### Developer DTOs
- **Server-controlled fields** (never accepted in requests; preserved on update): `developerId`, `createdAt`, `updatedAt`.
- **`CreateDeveloperRequestDTO` (`POST`) & `UpdateDeveloperRequestDTO` (`PUT`):**
  - `name` (`String`, required, non-blank)
  - `email` (`String`, required, unique)
  - `phoneNumber` (`String`, required, unique)
  - `bio` (`String`, required, non-blank)
  - `city` (`String`, optional — on `PUT`, omitting or passing `null` sets `city` to `null`)
  - `yearsOfExperience` (`Double`, optional, `0.0`–`60.0`)
  - `gitHubUrl` (`String`, optional, unique when non-null)
  - `linkedInUrl` (`String`, optional, unique when non-null)
  - `skills` (`List<String>`, optional skill names resolved case-insensitively via `SkillRepository` and created if absent; on `PUT`, replaces existing skills)
- **`PatchDeveloperRequestDTO` (`PATCH`):**
  - Tracks presence per field via Jackson setter invocation.
  - **Omitted fields** remain unchanged.
  - **Explicit `null`** on optional fields (`city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`) clears the field to `null`; explicit `null` or `[]` on `skills` clears skills.
  - **Explicit `null` or blank** on required non-null columns (`name`, `email`, `phoneNumber`, `bio`) returns `400 Bad Request`.
- **`DeveloperResponseDTO`:**
  - Returns `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `gitHubUrl`, `linkedInUrl`, `skills` (`List<SkillSummaryDTO>` with `skillId`, `name`, `category`), `ownedProjects` (`List<ProjectSummaryDTO>` with `projectId`, `title`, `status`), `createdAt`, `updatedAt` (no recursive entity graphs).

### Project DTOs
- **Server-controlled fields:** `projectId`, `createdAt`, `updatedAt`.
- **`CreateProjectRequestDTO` (`POST`) & `UpdateProjectRequestDTO` (`PUT`):**
  - `title` (`String`, required, non-blank)
  - `description` (`String`, required, non-blank)
  - `status` (`ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`; defaults to `OPEN` on `POST`, required on `PUT`)
  - `ownerId` (`Long`, required — resolved via `DeveloperRepository`; returns `404` if unknown)
  - `members` (`List<ProjectMemberRequestDTO>`: `{ "developerId": Long, "memberRole": "OWNER" | "ADMIN" | "MENTOR" | "CONTRIBUTOR" }`, defaults `memberRole` to `CONTRIBUTOR`; duplicate `developerId` entries return `409 Conflict`; unknown `developerId` returns `404 Not Found`)
- **`PatchProjectRequestDTO` (`PATCH`):**
  - **Omitted fields** remain unchanged.
  - **Explicit `null` or `[]`** on `members` clears enrolled members.
  - **Explicit `null` or blank** on required fields (`title`, `description`, `status`, `ownerId`) returns `400 Bad Request`.
- **`ProjectResponseDTO`:**
  - Returns `projectId`, `title`, `description`, `status`, `owner` (`DeveloperSummaryDTO`: `developerId`, `name`, `email`), `members` (`List<ProjectMemberResponseDTO>`: `id`, `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

---

## 4. Postman Collection & Checks Performed

- Import [DevConnect_GroupB.postman_collection.json](DevConnect_GroupB.postman_collection.json) into Postman (uses `{{baseUrl}}` defaulting to `http://localhost:8080`).
- Automated unit & MockMvc tests in `src/test/java/com/devconnect/DevConnect/`:
  - `DeveloperServiceImplTest` — create, duplicate email conflict, missing ID `404`, `PUT` full update preserving ID, `PATCH` preserving omitted fields & handling explicit `null`.
  - `ProjectServiceImplTest` — create with owner/member resolution, unknown owner `404`, duplicate member conflict `409`, `PUT` member replacement, `PATCH` partial update, unknown developer `404` on projects-by-developer.
  - `ControllerMockMvcTest` — HTTP status codes (`201`, `200`, `204`, `404`, `409`), JSON DTO contracts, and PATCH field-presence tracking.
- **Note on live DB verification:** End-to-end PostgreSQL persistence checks should be executed locally once your PostgreSQL `devconnectB` instance is running using the included Postman collection.
