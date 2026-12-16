# DevConnect API - Group B (Lab 01)

Completed Spring Boot implementation for the Developer and Project modules in Spring Boot Lab 01.

## Implemented functionality

Both modules use request/response DTOs at controller boundaries, service-layer mapping, Spring Data JPA repositories, and PostgreSQL persistence.

- Developer: create, list, retrieve by ID, full replacement (`PUT`), partial update (`PATCH`), and skill search.
- Project: create, list, retrieve by ID, full replacement (`PUT`), partial update (`PATCH`), skill search, and lookup by developer ID.
- Project lookup by developer includes projects the developer owns and projects they joined through `ProjectMember`.
- Project skill search uses the entity model supplied in the starter: a project matches when its owner or at least one project member has the requested skill. `Project` does not contain a direct skill relationship in the starter.
- Related entities are referenced by IDs on input and returned as bounded summaries. JPA entities are not returned by controllers.
- Duplicate developer email, phone number, GitHub username, or LinkedIn URL is treated as a conflict.
- Empty list/search results return `200 OK` with `[]`. Missing records return `404`; duplicate/database conflicts return `409`; invalid request data returns `400`.

## Requirements

- Java 17 or newer
- PostgreSQL 13 or newer
- Maven (or the included Maven wrapper)

## Local database setup

Create a database and a local application user in PostgreSQL. Use your own password; do not commit it.

```sql
CREATE DATABASE devconnectB;
CREATE USER devconnect_b WITH PASSWORD 'replace-with-your-local-password';
GRANT ALL PRIVILEGES ON DATABASE devconnectB TO devconnect_b;
```

For PostgreSQL versions/configurations that require explicit schema permissions, connect to `devconnectB` and run:

```sql
GRANT ALL ON SCHEMA public TO devconnect_b;
```

Set the connection values in your terminal before starting the application.

### Windows PowerShell

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnectB"
$env:DB_USERNAME = "devconnect_b"
$env:DB_PASSWORD = "replace-with-your-local-password"
$env:DDL_AUTO = "update"
.\mvnw.cmd spring-boot:run
```

### macOS / Linux

```bash
export DB_URL="jdbc:postgresql://localhost:5432/devconnectB"
export DB_USERNAME="devconnect_b"
export DB_PASSWORD="replace-with-your-local-password"
export DDL_AUTO="update"
./mvnw spring-boot:run
```

The application listens on `http://localhost:8080`. A local PostgreSQL database is required when running the application normally. The automated test profile uses an in-memory H2 database and does not require PostgreSQL.

## Skills seed data

The starter has a `Skill` entity but no skill-management endpoint. Run `db/seed-skills.sql` once against `devconnectB` to create sample skills. To find their generated IDs, run:

```sql
SELECT id, name, category FROM skills ORDER BY id;
```

Use those IDs in `skillIds` when creating/updating a developer. Unknown IDs produce `404 Not Found`.

## API endpoints

Base URL: `http://localhost:8080`

### Developers

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer |
| `GET` | `/api/v1/developers` | List all developers |
| `GET` | `/api/v1/developers/{id}` | Retrieve one developer |
| `PUT` | `/api/v1/developers/{id}` | Replace all mutable profile fields |
| `PATCH` | `/api/v1/developers/{id}` | Update only supplied fields |
| `GET` | `/api/v1/developers/search?skill=Java` | Search by exact skill name, case-insensitive |

Developer request fields:

- `name` (string), `email` (string), `phoneNumber` (string), `bio` (string), `yearsOfExperience` (number) are required for `POST` and `PUT`.
- `githubUrl` (the GitHub username stored by the starter model), `linkedinUrl`, and `city` are optional strings. An omitted optional field in a `PUT` is treated as `null`.
- `skillIds` is an array of existing skill IDs. Omit it or pass `[]` on create for no skills; it is required in a `PUT` and `[]` removes all skills.

Example create request:

```json
{
  "name": "Aarav Sharma",
  "email": "aarav@example.com",
  "phoneNumber": "+91 9876543210",
  "bio": "Backend developer interested in distributed systems.",
  "yearsOfExperience": 2.5,
  "githubUrl": "aarav-sharma",
  "linkedinUrl": "https://www.linkedin.com/in/aarav-sharma",
  "city": "Bengaluru",
  "skillIds": []
}
```

### Projects

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/v1/projects` | Create a project |
| `GET` | `/api/v1/projects` | List all projects |
| `GET` | `/api/v1/projects/{id}` | Retrieve one project |
| `PUT` | `/api/v1/projects/{id}` | Replace all mutable project fields and members |
| `PATCH` | `/api/v1/projects/{id}` | Update only supplied fields |
| `GET` | `/api/v1/projects/search?skill=Java` | Search projects by owner/member skill |
| `GET` | `/api/v1/projects/developer/{developerId}` | Find projects owned by or joined by a developer |

Project request fields:

- `title`, `description`, `status`, and `ownerId` are required for `POST` and `PUT`.
- `status` must be one of `OPEN`, `IN_PROGRESS`, `COMPLETED`, or `CANCELLED`.
- `memberIds` is a list of existing developer IDs. It may not contain the owner ID or duplicate IDs. An empty list removes all member associations.

Example create request (replace IDs with IDs from your database):

```json
{
  "title": "Campus Collaboration Hub",
  "description": "A platform for students to discover and collaborate on projects.",
  "status": "OPEN",
  "ownerId": 1,
  "memberIds": [2]
}
```

## PUT and PATCH semantics

`PUT` is a full replacement of the mutable fields in the relevant request DTO. Server-managed IDs and creation timestamps are preserved.

`PATCH` updates only properties actually included in the JSON body. The DTO setters record which properties were supplied, so omitted properties remain unchanged even when their current value is `null`.

- For developers, explicit `null` clears `githubUrl`, `linkedinUrl`, and `city`. Explicit `null` for required fields (`name`, `email`, `phoneNumber`, `bio`, or `yearsOfExperience`) is rejected with `400`. Explicit `null` or `[]` for `skillIds` clears skills.
- For projects, explicit `null` for `title`, `description`, `status`, or `ownerId` is rejected with `400`. Explicit `null` or `[]` for `memberIds` removes all members.

## Response DTOs

Developer responses contain the developer ID, profile fields, a sorted list of skill names, and server-managed `createdAt`/`updatedAt` timestamps.

Project responses contain project fields, `ownerId`/`ownerName`, bounded member summaries (`developerId`, `developerName`, `role`, `joinedAt`), and `createdAt`/`updatedAt`. They do not expose nested JPA entities, preventing recursive JSON relationships.

## Verification

Run the test suite:

```bash
./mvnw test
```

(or `mvnw.cmd test` on Windows).

A Postman collection is included at `postman/DevConnect-Lab01.postman_collection.json`. Import it into Postman, set `baseUrl` to `http://localhost:8080`, and set `javaSkillId` and `springSkillId` to the IDs returned by the SQL skill query. Run the developer creation requests first; their returned IDs populate the collection variables used by the project requests.

Checklist to verify against PostgreSQL:

1. Create a developer and retrieve it by its returned ID.
2. List developers and search for a seeded matching skill, then search for a non-matching skill.
3. Perform a developer `PUT`, then a developer `PATCH` that changes only `city`; confirm all other fields remain unchanged.
4. Create a project with a valid owner and member, retrieve it, list projects, and run project skill search.
5. Retrieve projects for both the owner and a member using `/api/v1/projects/developer/{developerId}`.
6. Perform project `PUT` and `PATCH`; verify omitted project fields and members remain unchanged during PATCH.
7. Check unknown IDs (`404`), duplicate developer identity fields (`409`), invalid references (`404`), and invalid request values (`400`).
8. Restart the application and confirm the created/updated records remain in PostgreSQL.

## Notes

- `src/test/resources/application.properties` configures H2 only for tests. Production/local runtime uses PostgreSQL settings from `src/main/resources/application.properties`.
- No credentials are stored in the repository. Configure secrets using environment variables.
- The project has not been pushed to a personal GitHub repository. Create your own repository and push this completed folder before submitting the link through the assignment form.
