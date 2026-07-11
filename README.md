# Procedures API 🏥

This microservice is designed to manage patient procedures, handling both those taken by and assigned to a patient.

[![Java](https://img.shields.io/badge/Java-17-blue.svg)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring WebFlux](https://img.shields.io/badge/Spring%20WebFlux-3.1.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Docker](https://img.shields.io/badge/Docker-ready-blue.svg)](https://www.docker.com/)

## Table of Contents 📖

- [Description](#description)
- [Features](#features-star)
- [Tech Stack](#tech-stack-computer)
- [Architecture](#architecture-building_construction)
- [Installation](#installation-wrench)
- [Usage](#usage-rocket)
- [API Reference](#api-reference-book)
- [Project Structure](#project-structure-folder)
- [Contributing](#contributing-handshake)
- [License](#license-memo)
- [Footer](#footer-email)

## Description 📝

The `procedures` microservice is responsible for managing medical procedures related to patients. It allows for tracking procedures that a patient has undergone or that have been assigned to them. Built with a focus on Clean Architecture principles, it separates concerns for maintainability and scalability.

## Features ⭐

- **Procedure Management:** Create, retrieve, update, and manage patient procedures.
- **Patient-Centric Views:** Retrieve procedures for a patient, both for current front-end display and historical records.
- **Doctor-Centric Retrieval:** Fetch procedures assigned to specific doctors.
- **Status and Date Updates:** Allows updating the status and scheduled date of procedures.
- **Secure API:** Implements JWT-based OAuth2 resource server for secure access.
- **Reactive Programming:** Utilizes Spring WebFlux and Reactor for asynchronous, non-blocking operations.
- **Database Integration:** Integrates with PostgreSQL via R2DBC for reactive data access.
- **Encryption:** Patient IDs are encrypted for secure transmission.
- **Security Headers:** Implements security headers for enhanced protection.

## Tech Stack 💻

- **Languages:** Java 17
- **Frameworks:** Spring Boot, Spring WebFlux, Project Reactor
- **Database:** PostgreSQL (via R2DBC)
- **Build Tool:** Gradle
- **Containerization:** Docker
- **Security:** Spring Security (OAuth2 Resource Server, JWT)
- **Utilities:** Lombok, ReactiveCommons Utils

## Architecture 🏗️

This project follows the **Clean Architecture** principles, with distinct layers for:

- **Domain:** Core business logic, entities, and use cases. (e.g., `domain/model`, `domain/usecase`)
- **Infrastructure:** Implements interfaces defined in the domain, handles external concerns like databases, APIs, and security. (e.g., `infrastructure/driven-adapters`, `infrastructure/entry-points`)
  - **Driven Adapters:** Implementations for data access (R2DBC PostgreSQL).
  - **Entry Points:** Expose the application's functionality (Reactive Web API).
- **Application:** The main entry point and configuration assembly.

For more details on the architectural concepts, refer to the [Clean Architecture article](https://medium.com/bancolombia-tech/clean-architecture-aislando-los-detalles-4f9530f35d7a).

![Clean Architecture Diagram](https://miro.medium.com/max/1400/1*ZdlHz8B0-qu9Y-QO3AXR_w.png)

## Installation 🔧

### Prerequisites

- **Java Development Kit (JDK):** Version 17 or higher.
- **Gradle:** For building the project.
- **Docker:** For running the PostgreSQL database and the application.
- **PostgreSQL:** A running PostgreSQL instance.

### Steps

1.  **Clone the Repository:**
    ```bash
    git clone https://github.com/oscar-alvarado24/procedures.git
    cd procedures
    ```

2.  **Configure Environment Variables:**
    Ensure you have a `SECRET_KEY` environment variable set for encryption/decryption. This key should be a Base64 encoded string representing a 16, 24, or 32-byte AES key.

    For database connection, configure `application-*.yaml` files or environment variables with your PostgreSQL credentials.

3.  **Build the Project:**
    ```bash
    ./gradlew build
    ```

4.  **Run with Docker (Recommended):**
    A `Dockerfile` is provided for containerizing the application. You can build and run the Docker image:
    ```bash
    docker build -t procedures-api .
    docker run -p 8070:8070 -e SECRET_KEY=<your_base64_secret_key> procedures-api
    ```
    *Note: Replace `<your_base64_secret_key>` with your actual secret key.* 

5.  **Run Directly (using Spring Boot):**
    Ensure your `application.yaml` (or environment-specific YAML) is configured correctly for your database connection and other properties.
    ```bash
    ./gradlew bootRun
    ```

## Usage 🚀

This microservice exposes a RESTful API for managing patient procedures. Below are examples of how to interact with the API.

**Note:** All patient IDs used in query parameters are expected to be encrypted using the service's secret key.

### 1. Get Procedures for Patient (Front-end View)

Retrieves a limited set of procedures for a patient, suitable for immediate display.

- **Endpoint:** `GET /api/procedure/get-procedure-by-patient/front-version`
- **Query Parameter:** `patient` (encrypted patient ID)
- **Role:** `PACIENTES`

**Example Request:**
```http
GET /api/procedure/get-procedure-by-patient/front-version?patient=ENCRYPTED_PATIENT_ID
```

### 2. Get Patient Procedure History

Retrieves the complete procedure history for a patient.

- **Endpoint:** `GET /api/procedure/get-procedure-by-patient/history-version`
- **Query Parameter:** `patient` (encrypted patient ID)
- **Role:** `PACIENTES`

**Example Request:**
```http
GET /api/procedure/get-procedure-by-patient/history-version?patient=ENCRYPTED_PATIENT_ID
```

### 3. Save New Procedures

Creates one or more new procedures.

- **Endpoint:** `POST /api/procedure/save`
- **Request Body:** A JSON object containing a list of procedures.
- **Role:** `ADMIN`, `PACIENTES`

**Example Request Body:**
```json
{
  "procedures": [
    {
      "name": "Appendectomy",
      "doctorId": 123456,
      "date": "2023-10-27T10:00:00",
      "patientId": 789012,
      "observations": "Routine appendectomy.",
      "status": "ATTENDED",
      "orderNumber": 1,
      "cost": 5000
    }
  ]
}
```

### 4. Get Procedures by Doctors

Retrieves procedures assigned to a list of doctors.

- **Endpoint:** `GET /api/procedure/get-procedure-by-doctors/{doctorIds}`
- **Path Variable:** `doctorIds` (comma-separated list of doctor IDs)

**Example Request:**
```http
GET /api/procedure/get-procedure-by-doctors/1001,1002,1003
```

### 5. Update Procedure Date

Updates the scheduled date for a specific procedure.

- **Endpoint:** `PUT /api/procedure/update-date/{date}/{id}`
- **Path Variables:**
  - `date`: The new date in ISO format (e.g., `2023-10-27T10:00:00`)
  - `id`: The ID of the procedure to update.

**Example Request:**
```http
PUT /api/procedure/update-date/2023-11-15T14:30:00/123
```

### 6. Update Procedure Status

Updates the status of a specific procedure.

- **Endpoint:** `PUT /api/procedure/update-status/{status}/{id}`
- **Path Variables:**
  - `status`: The new status (e.g., `ATTENDED`, `CANCELLED`, `REQUIRED`). Must be one of the defined `Status` enum values.
  - `id`: The ID of the procedure to update.

**Example Request:**
```http
PUT /api/procedure/update-status/ATTENDED/456
```

## API Reference 📚

This service exposes the following endpoints:

| Method | Path                                                        | Description                                       |
| :----- | :---------------------------------------------------------- | :------------------------------------------------ | 
| GET    | `/api/procedure/get-procedure-by-patient/front-version`     | Get procedures for patient (front-end view)       |
| GET    | `/api/procedure/get-procedure-by-patient/history-version`   | Get patient's full procedure history              |
| POST   | `/api/procedure/save`                                       | Save one or more new procedures                   |
| GET    | `/api/procedure/get-procedure-by-doctors/{doctorIds}`       | Get procedures by a list of doctor IDs            |
| PUT    | `/api/procedure/update-date/{date}/{id}`                    | Update the date of a procedure                    |
| PUT    | `/api/procedure/update-status/{status}/{id}`                | Update the status of a procedure                  |
| GET    | `/actuator/**`                                              | Health and monitoring endpoints (permitAll)       |

**Security:** All endpoints except `/actuator/**` and OPTIONS requests require authentication via JWT, with specific role-based authorization applied to certain endpoints.

## Project Structure 📂

The project follows a layered architecture:

```
procedures/
├── .gradle/
├── applications/app-service/
│   ├── src/main/java/com/colombia/eps/
│   │   ├── config/
│   │   ├── MainApplication.java
│   │   └── ...
│   └── src/test/
├── deployment/
│   └── Dockerfile
├── domain/
│   ├── model/src/main/java/com/colombia/eps/model/procedure/
│   │   ├── Procedure.java
│   │   └── Status.java
│   └── usecase/src/main/java/com/colombia/eps/usecase/procedure/
│       └── ProcedureUseCase.java
├── infrastructure/
│   ├── driven-adapters/r2dbc-postgresql/
│   │   ├── src/main/java/com/colombia/eps/r2dbc/
│   │   │   ├── config/
│   │   │   ├── entity/
│   │   │   └── gateway/
│   │   │   └── helper/
│   │   └── src/test/
│   ├── entry-points/reactive-web/
│   │   ├── src/main/java/com/colombia/eps/api/
│   │   │   ├── config/
│   │   │   ├── dto/
│   │   │   ├── handler/
│   │   │   ├── helper/
│   │   │   ├── mapper/
│   │   │   └── middlewares/
│   │   │   └── RouterRest.java
│   │   └── src/test/
│   └── helpers/exceptions/
├── gradle/
│   ├── wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
├── README.md
├── build.gradle
├── gradle.properties
├── gradlew
└── settings.gradle
```

## Contributing 🤝

Contributions are welcome! Please follow these guidelines:

1.  Fork the repository.
2.  Create a new branch for your feature or bug fix.
3.  Make your changes and ensure all tests pass.
4.  Submit a pull request.

## License 📄

This project is not currently under any specified license. Please refer to the repository owner for licensing details.

## Footer 📧

© 2023 **Procedures API** | [View on GitHub](https://github.com/oscar-alvarado24/procedures) | [Fork Us](https://github.com/oscar-alvarado24/procedures/fork) | ⭐ Star Us

**Author:** Oscar Alvarado
**Contact:** [oscar.alvarado24@example.com](mailto:oscar.alvarado24@example.com)

---

---
**<p align="center">Generated by [ReadmeCodeGen](https://www.readmecodegen.com/)</p>**