# DevConnect API

## Assignment Details
- Assignment: Spring Boot Lab 01
- Group: A
- Framework: Spring Boot
- Language: Java
- Database: PostgreSQL

## Project Description
DevConnect is a REST API connecting developers with projects. It supports developer and project management, skill-based searching, and project lookup by developer.

## Technologies
- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven

## Setup Instructions
1. Clone this repository.
2. Create a PostgreSQL database named devconnecta.
3. Create a PostgreSQL user named devconnect_a and grant database access.
4. Configure DB_URL, DB_USERNAME, and DB_PASSWORD environment variables.
5. Run the application using ./mvnw spring-boot:run.
6. API base URL: http://localhost:8080

## Developer Endpoints
| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/developers | List developers |
| GET | /api/v1/developers/{id} | Get developer |
| POST | /api/v1/developers | Create developer |
| PUT | /api/v1/developers/{id} | Replace developer |
| PATCH | /api/v1/developers/{id} | Partially update developer |
| GET | /api/v1/developers/search?skill=Java | Search by skill |

## Project Endpoints
| Method | Endpoint | Description |
|---|---|---|
| GET | /api/v1/projects | List projects |
| GET | /api/v1/projects/{id} | Get project |
| POST | /api/v1/projects | Create project |
| PUT | /api/v1/projects/{id} | Replace project |
| PATCH | /api/v1/projects/{id} | Partially update project |
| GET | /api/v1/projects/search?skill=Java | Search by skill |
| GET | /api/v1/projects/developers/{id} | Projects by developer |

## Request Fields

Developer: name, email, phoneNumber, bio, yearsOfExperience, githubURL, linkedInURL, skills.

Project: projectTitle, description, githubUrl, ownerId, techStack.

Skills and technologies must already exist in the database.

## Error Handling
- 400: Validation failure or invalid request.
- 404: Requested resource not found.
- 409: Duplicate developer registration.

Error responses include status, error, message, path, and timestamp. Validation errors include field-level details.

## PATCH Behavior
Only supplied, non-null fields are updated. Omitted fields and explicit null values remain unchanged.

## Verification Checklist
- [x] Developer create, list, retrieve, PUT and PATCH.
- [x] Developer skill search.
- [x] Project create, list, retrieve, PUT and PATCH.
- [x] Project skill search.
- [x] Projects by developer ID.
- [x] Request validation.
- [x] Unknown IDs return 404.
- [x] Duplicate developer returns 409.
- [x] PATCH null handling.
- [x] Database persistence after restart.

## Database Configuration
Credentials are supplied through environment variables and must not be committed to Git.

## Incomplete Work
No known incomplete API functionality at the time of writing.
