# DevConnect — Spring Boot Lab 01 (Group A)

DevConnect is a PostgreSQL-backed REST API for developer profiles and projects. A developer can have skills, own projects, and belong to projects through membership records. A project has an owner and a technology stack drawn from the same skill catalog.

## Local setup

Use JDK 17 or newer and a running PostgreSQL instance. The included Maven wrapper downloads Maven and dependencies on first use. On a fresh installation, connect with `psql` as a PostgreSQL administrator and create the role and database:

```sql
CREATE ROLE devconnect_a LOGIN;
\password devconnect_a
CREATE DATABASE devconnecta OWNER devconnect_a;
```

If the database and role already exist, use their connection settings and ensure the role can create tables in the database schema. Use a separate database for verification. Hibernate updates the configured schema when the app starts.

From the repository root in PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/devconnecta'
$env:SPRING_DATASOURCE_USERNAME = 'devconnect_a'
$env:SPRING_DATASOURCE_PASSWORD = Read-Host -Prompt 'PostgreSQL password' -MaskInput
.\mvnw.cmd spring-boot:run
```

The URL and username above are the defaults. Set `SPRING_DATASOURCE_PASSWORD` to the local role password. On macOS or Linux, export the same variables and run `./mvnw spring-boot:run`. Check `GET http://localhost:8080/health` after startup.

## Endpoints

| Method | Path | Success |
| --- | --- | --- |
| POST | `/api/v1/developers` | 201, created developer |
| GET | `/api/v1/developers` | 200, developer array |
| GET | `/api/v1/developers/{id}` | 200, developer |
| PUT | `/api/v1/developers/{id}` | 200, replaced developer |
| PATCH | `/api/v1/developers/{id}` | 200, updated developer |
| GET | `/api/v1/developers/search?skill={name}` | 200, developer array |
| POST | `/api/v1/projects` | 201, created project |
| GET | `/api/v1/projects` | 200, project array |
| GET | `/api/v1/projects/{id}` | 200, project |
| PUT | `/api/v1/projects/{id}` | 200, replaced project |
| PATCH | `/api/v1/projects/{id}` | 200, updated project |
| GET | `/api/v1/projects/search?skill={name}` | 200, project array |
| GET | `/api/v1/projects/developers/{id}` | 200, projects owned by the developer or linked through a membership |

Skill searches use a case-insensitive exact name match. List and search routes return `[]` when there are no results. Projects-by-developer returns `[]` for an existing developer with no matching projects. A missing resource in a get or update path, or a missing developer in the projects-by-developer path, returns 404.

## Request and response fields

| Module | Required on POST and PUT | Optional on POST and PUT | Added in responses |
| --- | --- | --- | --- |
| Developer | `name` (2–100 characters), `email` (valid and up to 255 characters), `phoneNumber` (E.164), `bio` (up to 2,000 characters), `yearsOfExperience` (0–60, decimals accepted) | `githubUrl`, `linkedInUrl` (URLs up to 255 characters), `skillIds` (array of existing skill IDs) | `developerId`, `createdAt`, `updatedAt` |
| Project | `projectTitle`, `description` (each up to 255 characters), `ownerId` (existing developer ID) | `githubUrl` (HTTP(S) URL up to 255 characters), `skillIds` (array of existing skill IDs) | `projectId`, `createdAt` |

The response includes the request fields and the server-managed fields shown above. Older developer rows can have a null `yearsOfExperience` until that field is supplied in an update. Dates are server-local ISO date-times. Skill IDs are returned in ascending order. Project memberships are maintained by the existing membership relationship outside these write routes.

- **PUT** replaces all writable fields. Supply all required fields. Omitting a URL clears it. Omitting `skillIds` clears the skill list. POST uses those same defaults.
- **PATCH** changes supplied fields only. An empty object preserves the record. A URL set to `null` is cleared. A supplied skill array replaces the list, and `[]` clears it.
- **400 Bad Request** covers malformed JSON, unknown fields (including generated IDs and timestamps), explicit null for required fields or `skillIds`, and nonexistent skill or owner IDs. Arrays must contain positive skill IDs. Repeated IDs in an array are stored once.
- **409 Conflict** applies to a duplicate developer email or phone number, including on updates. Keeping the current developer's own values is allowed. Contact values are checked as supplied. Project titles can repeat, and the existing membership constraint permits one row per developer and project.

### Example developer

POST body for `/api/v1/developers`:

```json
{
  "name": "Ada Lab",
  "email": "ada@example.com",
  "phoneNumber": "+12025550123",
  "bio": "I build Spring Boot APIs.",
  "githubUrl": "https://github.com/example",
  "yearsOfExperience": 2.5,
  "skillIds": [1, 2]
}
```

201 response:

```json
{
  "developerId": 1,
  "name": "Ada Lab",
  "email": "ada@example.com",
  "phoneNumber": "+12025550123",
  "bio": "I build Spring Boot APIs.",
  "githubUrl": "https://github.com/example",
  "linkedInUrl": null,
  "yearsOfExperience": 2.5,
  "skillIds": [1, 2],
  "createdAt": "2026-12-11T14:00:00",
  "updatedAt": "2026-12-11T14:00:00"
}
```

### Example project

POST body for `/api/v1/projects` using the developer ID from the previous response:

```json
{
  "projectTitle": "DevConnect Lab",
  "description": "An API for developers.",
  "ownerId": 1,
  "skillIds": [1, 2]
}
```

201 response:

```json
{
  "projectId": 1,
  "projectTitle": "DevConnect Lab",
  "description": "An API for developers.",
  "ownerId": 1,
  "githubUrl": null,
  "skillIds": [1, 2],
  "createdAt": "2026-12-11T14:01:00"
}
```

A PATCH of `{"githubUrl": null, "skillIds": []}` clears a GitHub link and all skill associations while preserving other fields.

## Verification

With the database variables set, run `.\mvnw.cmd verify` on Windows or `./mvnw verify` on macOS or Linux. The repository integration test rolls back its fixtures. It checks that case-insensitive skill joins return each result once and that owner and member lookups exclude unrelated developers.

Start the app and use `psql` or a PostgreSQL client to insert the two Postman fixtures in the verification database:

```sql
INSERT INTO skills (name, category)
VALUES ('Lab01-Java', 'Language'), ('LAB01-JAVA', 'Framework')
RETURNING skill_id;
```

Set `skillId1` and `skillId2` to the returned IDs. Import [the Postman collection](DevConnect-Lab-01.postman_collection.json) and run both folders in order. The collection sets `developerId` and `projectId` as it creates records. With Newman installed, the same suite runs from the command line. Replace `1` and `2` with the IDs returned for your database.

```powershell
newman run DevConnect-Lab-01.postman_collection.json --env-var "skillId1=1" --env-var "skillId2=2"
```

To check persistence, save the final developer and project responses, restart the app with the same database, and fetch both records by ID again.

Verified on December 11, 2026 using JDK 24 and an isolated PostgreSQL 19 database. Maven `verify` built the executable JAR and passed both JUnit tests. Newman passed all 37 checks across the 13 routes. The packaged app started successfully and returned the same developer and project data after restart.
