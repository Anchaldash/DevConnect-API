# DevConnect API

## Assignment Details
- Assignment: Spring Boot Lab 01
- Group: A
- Framework: Spring Boot
- Language: Java 17
- Database: PostgreSQL

## Project Description
DevConnect is a REST API connecting developers with projects. It supports developer and project CRUD operations, skill-based searching, and project lookup by developer ID.

## Technologies
- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven

## Setup Instructions
1. Clone this repository.
2. Create a PostgreSQL database named `devconnecta`.
3. Create a PostgreSQL user named `devconnect_a` and grant database access.
4. Configure these environment variables:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
5. Run the application:
   `./mvnw spring-boot:run`
6. API base URL: `http://localhost:8080/api/v1`

Database credentials must be configured locally and must not be committed to Git.

## Developer Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/developers` | List developers |
| GET | `/api/v1/developers/{id}` | Get developer by ID |
| POST | `/api/v1/developers` | Create developer |
| PUT | `/api/v1/developers/{id}` | Replace developer |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |

## Project Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{id}` | Get project by ID |
| POST | `/api/v1/projects` | Create project |
| PUT | `/api/v1/projects/{id}` | Replace project |
| PATCH | `/api/v1/projects/{id}` | Partially update project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developers/{id}` | Get projects by developer ID |

## Request DTO Fields

### Developer
- `name`
- `email`
- `phoneNumber`
- `bio`
- `githubUrl`
- `linkedInUrl`
- `yearsOfExperience`
- `skills`

### Project
- `projectTitle`
- `description`
- `githubUrl`
- `ownerId`
- `techStack`

Referenced skills and technologies must already exist in the database.

## Response DTO Fields

### Developer Response
- `id`
- `name`
- `email`
- `bio`
- `yearsOfExperience`
- `githubUrl`
- `linkedinUrl`
- `skills`
- `activeProjectCount`
- `createdAt`
- `updatedAt`

### Project Response
- `id`
- `projectTitle`
- `description`
- `githubUrl`
- `ownerId`
- `ownerName`
- `techStack`
- `createdAt`

Entities are not returned directly by the controllers. API responses use response DTOs.

## PUT and PATCH Behavior
- PUT replaces the editable resource fields using the full update request DTO.
- PATCH updates only supplied, non-null fields.
- Omitted fields and explicit null values remain unchanged.
- Resource IDs and server-managed fields such as creation timestamps are preserved during updates.

## Error Handling
- `400 Bad Request`: Validation failure or invalid request.
- `404 Not Found`: Requested resource, developer, or skill not found.
- `409 Conflict`: Duplicate developer registration.

Error responses include status, error, message, path, and timestamp. Validation errors include field-level details.

## Postman Testing

Import `DevConnect-Postman-Collection.json` into Postman.

The collection includes requests for:
- Creating, listing, retrieving, updating, and partially updating developers.
- Searching developers by matching and non-matching skills.
- Creating, listing, retrieving, updating, and partially updating projects.
- Searching projects by matching and non-matching skills.
- Retrieving projects by developer ID.
- Testing unknown resource IDs and duplicate developer registration.

Base URL variable: `http://localhost:8080/api/v1`.

## Verification Checklist
- [x] Developer create, list, retrieve, PUT, and PATCH.
- [x] Developer skill search with matching and non-matching results.
- [x] Project create, list, retrieve, PUT, and PATCH.
- [x] Project skill search with matching and non-matching results.
- [x] Projects by developer ID.
- [x] Request validation.
- [x] Unknown IDs return 404.
- [x] Duplicate developer registration returns 409.
- [x] PATCH preserves omitted fields.
- [x] Database persistence verified during API testing.

## Incomplete Work
No known incomplete API functionality at the time of writing.
