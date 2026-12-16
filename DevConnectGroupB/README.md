# DevConnect API – Spring Boot Lab 01

**Group:** Group B  
**Project:** DevConnect API  
**Repository:** [SpringBoot-LAB-1](https://github.com/Durgesh22A/SpringBoot-LAB-1)

## Overview

DevConnect is a RESTful backend application developed using Spring Boot. It provides APIs to manage developer profiles and collaborative projects.

This project implements the Developer and Project modules as part of Spring Boot Lab 01. It follows a layered architecture and uses Data Transfer Objects (DTOs) to separate API requests and responses from database entities.

## Technologies Used

- Java 17+
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- H2 Database (testing)
- Maven
- Postman

## Features

### Developer Module
- Create a developer profile.
- Retrieve all developers.
- Retrieve a developer by ID.
- Perform full updates using PUT.
- Perform partial updates using PATCH.
- Search developers by skill.

### Project Module
- Create a project.
- Retrieve all projects.
- Retrieve a project by ID.
- Perform full updates using PUT.
- Perform partial updates using PATCH.
- Search projects based on developer skills.
- Retrieve projects associated with a particular developer.

### Additional Features
- Separate request and response DTOs.
- Service-layer entity mapping.
- Spring Data JPA repository queries.
- PostgreSQL database integration.
- Centralized exception handling.
- Duplicate record detection.
- Proper HTTP response statuses.
- Relationship management between developers and projects.

## Project Architecture

The application follows a layered architecture:

```text
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
PostgreSQL Database
```

**Controller Layer:** Handles HTTP requests, responses and DTOs.

**Service Layer:** Contains business logic and converts DTOs into entities and entities into response DTOs.

**Repository Layer:** Handles database operations using Spring Data JPA and custom JPQL queries.

**Entity Layer:** Defines the database models and relationships.

**DTO Layer:** Defines the request and response structures exposed through the API.

## Prerequisites

Before running the application, install:

1. Java Development Kit (JDK) 17 or newer.
2. PostgreSQL 13 or newer.
3. Maven or the included Maven Wrapper.
4. Postman (for API testing).

## Database Configuration

### Step 1: Create the Database

Open PostgreSQL and execute:

```sql
CREATE DATABASE devconnectB;

CREATE USER devconnect_b
WITH PASSWORD 'your_local_password';

GRANT ALL PRIVILEGES
ON DATABASE devconnectB
TO devconnect_b;
```

For PostgreSQL configurations requiring explicit schema permissions, connect to `devconnectB` and execute:

```sql
GRANT ALL ON SCHEMA public TO devconnect_b;
```

### Step 2: Configure Environment Variables

The application uses environment variables for database configuration.

**Windows PowerShell:**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/devconnectB"
$env:DB_USERNAME = "devconnect_b"
$env:DB_PASSWORD = "your_local_password"
$env:DDL_AUTO = "update"
```

**macOS / Linux:**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/devconnectB"
export DB_USERNAME="devconnect_b"
export DB_PASSWORD="your_local_password"
export DDL_AUTO="update"
```

Never commit actual database passwords or credentials to GitHub.

## Running the Application

Clone the repository:

```bash
git clone https://github.com/Durgesh22A/SpringBoot-LAB-1.git
```

Navigate to the Spring Boot project directory:

```bash
cd SpringBoot-LAB-1/DevConnectGroupB
```

Start the application.

**Windows:**

```cmd
mvnw.cmd spring-boot:run
```

**macOS / Linux:**

```bash
./mvnw spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

## API Documentation

Base URL:

```text
http://localhost:8080
```

### 1. Developer APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/developers` | Create a developer |
| GET | `/api/v1/developers` | Retrieve all developers |
| GET | `/api/v1/developers/{id}` | Retrieve developer by ID |
| PUT | `/api/v1/developers/{id}` | Fully update developer |
| PATCH | `/api/v1/developers/{id}` | Partially update developer |
| GET | `/api/v1/developers/search?skill=Java` | Search developers by skill |

### Developer Request Fields

| Field | Type | Description |
|---|---|---|
| name | String | Developer's full name |
| email | String | Developer's email address |
| phoneNumber | String | Developer's phone number |
| bio | String | Developer's introduction |
| yearsOfExperience | Number | Years of experience |
| githubUrl | String | GitHub username |
| linkedinUrl | String | LinkedIn profile URL |
| city | String | Developer's city |
| skillIds | Array | IDs of associated skills |

### Example: Create Developer

**POST** `/api/v1/developers`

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

### 2. Project APIs

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/projects` | Create a project |
| GET | `/api/v1/projects` | Retrieve all projects |
| GET | `/api/v1/projects/{id}` | Retrieve project by ID |
| PUT | `/api/v1/projects/{id}` | Fully update project |
| PATCH | `/api/v1/projects/{id}` | Partially update project |
| GET | `/api/v1/projects/search?skill=Java` | Search projects by skill |
| GET | `/api/v1/projects/developer/{developerId}` | Retrieve projects associated with a developer |

### Project Request Fields

| Field | Type | Description |
|---|---|---|
| title | String | Project title |
| description | String | Project description |
| status | String | Current project status |
| ownerId | Long | ID of the project owner |
| memberIds | Array | IDs of project members |

Supported project statuses:

- OPEN
- IN_PROGRESS
- COMPLETED
- CANCELLED

### Example: Create Project

**POST** `/api/v1/projects`

```json
{
  "title": "Campus Collaboration Hub",
  "description": "A platform for students to discover and collaborate on projects.",
  "status": "OPEN",
  "ownerId": 1,
  "memberIds": [2]
}
```

Replace the example IDs with valid developer IDs from your database.

## PUT vs PATCH

The application supports both full and partial updates.

**PUT – Full Update**

- Replaces all mutable fields.
- Required fields must be provided.
- Omitted optional fields are treated as null.
- Server-managed IDs and creation timestamps are preserved.

**PATCH – Partial Update**

- Updates only the fields supplied in the request.
- Omitted fields remain unchanged.
- Explicit null values are handled according to the field's rules.

For developers:
- Explicit null clears optional fields such as `githubUrl`, `linkedinUrl`, and `city`.
- Explicit null for required fields is rejected.
- Explicit null or an empty array for `skillIds` clears associated skills.

For projects:
- Explicit null for required fields is rejected.
- Explicit null or an empty array for `memberIds` removes all members.

## Database Relationships

The application maintains relationships between developers and projects.

- A developer can own projects.
- A developer can join projects as a member.
- A project has an associated owner.
- Projects can have multiple members.
- Projects can be retrieved using a developer ID.

Project skill-based search checks the skills of the project owner and its members, according to the existing entity model.

The application uses bounded DTOs to represent related records instead of exposing nested JPA entity relationships.

## Response Format

Developer responses include:

- Developer ID.
- Profile information.
- Skill names.
- Creation and update timestamps.

Project responses include:

- Project ID.
- Project title and description.
- Project status.
- Owner ID and owner name.
- Member summaries.
- Creation and update timestamps.

Persistence entities are not directly exposed through controller responses.

## HTTP Status Codes

| Status Code | Description |
|---|---|
| 200 OK | Successful retrieval or update |
| 201 Created | Resource successfully created |
| 400 Bad Request | Invalid request data |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Duplicate or database conflict |

Empty list and search results return `200 OK` with an empty array.

## Skill Seed Data

The project includes a SQL script:

```text
db/seed-skills.sql
```

Execute this script against the `devconnectB` database to insert sample skills.

To retrieve the generated skill IDs:

```sql
SELECT id, name, category
FROM skills
ORDER BY id;
```

Use these IDs in the `skillIds` field when creating or updating developers.

## Testing

The project includes an automated integration test suite.

Run tests using:

**Windows:**

```cmd
mvnw.cmd test
```

**macOS / Linux:**

```bash
./mvnw test
```

The test profile uses an in-memory H2 database.

### Postman Testing

A Postman collection is included at:

```text
postman/DevConnect-Lab01.postman_collection.json
```

Import the collection into Postman.

Set the following variables:

- `baseUrl` = `http://localhost:8080`
- `javaSkillId` = ID of the Java skill in your database.
- `springSkillId` = ID of the Spring skill in your database.

Create developers first so the returned IDs can be used in subsequent project requests.

### Verification Checklist

Before submission, verify the following:

- [ ] Create and retrieve a developer.
- [ ] Retrieve all developers.
- [ ] Perform a full developer update.
- [ ] Perform a partial developer update.
- [ ] Search developers using matching and nonmatching skills.
- [ ] Create and retrieve a project.
- [ ] Retrieve all projects.
- [ ] Perform a full project update.
- [ ] Perform a partial project update.
- [ ] Search projects using matching and nonmatching skills.
- [ ] Retrieve projects by developer ID.
- [ ] Verify unknown IDs return 404.
- [ ] Verify applicable duplicate cases return 409.
- [ ] Confirm database changes persist after restarting the application.
- [ ] Confirm API responses follow the DTO contracts.

**Note:** These are verification steps, not a claim that every check has already passed. Mark them complete after executing them successfully.

## Repository

GitHub Repository:

[https://github.com/Durgesh22A/SpringBoot-LAB-1](https://github.com/Durgesh22A/SpringBoot-LAB-1)

## Author

**Durgesh Kumar**

Spring Boot Lab 01 – Group B

---

*This project was developed as part of the Spring Boot course at Scaler School of Technology.*
