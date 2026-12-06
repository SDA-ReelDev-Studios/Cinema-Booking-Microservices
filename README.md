# Cinema Movie Booking Microservices

A microservices-based cinema movie booking system developed for the Software Design and Architecture (SDA) assignment.

The project separates the main cinema booking functions into independent Spring Boot services. The services use REST APIs for synchronous communication, Apache Kafka for asynchronous event communication, and MySQL for data storage. A browser-based frontend is also included.

> **Project status note:** This README describes the project structure and configuration found in the submitted repository, together with the setup requirements from the SDA assignment guideline. The `gateway/` directory currently contains only a placeholder, and the Docker Compose file does not define an API Gateway container. Therefore, API Gateway integration should not be considered available unless it is added separately.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Main Features and Microservices](#main-features-and-microservices)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation and Setup](#installation-and-setup)
- [Environment Configuration](#environment-configuration)
- [Running the Project with Docker Compose](#running-the-project-with-docker-compose)
- [Service Ports](#service-ports)
- [Frontend](#frontend)
- [API Testing with Postman](#api-testing-with-postman)
- [Main Booking Workflow](#main-booking-workflow)
- [Inter-Service Communication](#inter-service-communication)
- [Git Workflow](#git-workflow)
- [Troubleshooting](#troubleshooting)
- [Development Notes](#development-notes)

---

## Project Overview

The Cinema Movie Booking system allows customers to browse movies, select showtimes and seats, make payments, and receive booking confirmations.

The backend is divided into seven microservices:

1. User & Identity Service
2. Movie Catalog Service
3. Showtime Management Service
4. Seat Inventory Service
5. Booking & Ticket Service
6. Payment Service
7. Notification Service

Each service is responsible for a specific business function. This separation makes the system easier to develop, maintain, and extend.

## Main Features and Microservices

| Microservice | Main Responsibilities |
|---|---|
| **User & Identity** | User registration and login, authentication, JWT generation, user profiles, and role-based access for customers and administrators. |
| **Movie Catalog** | Manage movie information such as title, description, genre, duration, language, age rating, and poster. Support movie searching and filtering. |
| **Showtime Management** | Create, retrieve, update, and cancel showtimes. Manage ticket prices and validate screening schedules. |
| **Seat Inventory** | Display seat availability, temporarily lock selected seats during checkout, prevent double booking, and release seats after payment failure or lock expiry. |
| **Booking & Ticket** | Create and manage reservations, track booking status, generate booking references, and provide digital tickets with QR codes. |
| **Payment** | Simulate successful and failed payments, store payment status and transaction references, and prevent duplicate payment processing. |
| **Notification** | Consume booking-related Kafka events, generate notifications, record delivery status, and retry failed notification delivery. |

The responsibilities above describe the intended service scope in the assignment guideline. The availability of each individual feature depends on its current implementation.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot, Maven |
| Frontend | HTML, CSS, JavaScript, Bootstrap 5 (as specified in the assignment guideline) |
| Database | MySQL 8.0 |
| Message Broker | Apache Kafka (KRaft mode) |
| API Communication | REST API |
| Authentication | Spring Security and JWT |
| API Testing | Postman |
| Containerization | Docker and Docker Compose |
| Version Control | Git and GitHub |
| IDE | Visual Studio Code or IntelliJ IDEA |

**Java version note:** The assignment guideline standardises development on Java 21. The submitted repository currently has `java.version` set to `17` in the User & Identity Service `pom.xml`, while the other service POM files use Java 21. Align this setting with the team's agreed Java version before building that service locally.

## System Architecture

The system uses two communication approaches:

- **Synchronous communication (REST API):** Used when a service needs an immediate response from another service.
- **Asynchronous communication (Kafka):** Used to publish and consume events, such as booking confirmation or payment failure.

```mermaid
flowchart TD
    Customer[Customer] --> Frontend[Frontend]
    Frontend -. "Planned: API requests" .-> Gateway[API Gateway]
    Gateway -.-> Identity[User & Identity Service]
    Gateway -.-> Movie[Movie Catalog Service]
    Gateway -.-> Showtime[Showtime Management Service]
    Gateway -.-> Seat[Seat Inventory Service]
    Gateway -.-> Booking[Booking & Ticket Service]
    Gateway -.-> Payment[Payment Service]

    Identity --> MySQL[(MySQL)]
    Movie --> MySQL
    Showtime --> MySQL
    Seat --> MySQL
    Booking --> MySQL
    Payment --> MySQL
    Notification --> MySQL

    Booking <--> Kafka[(Apache Kafka)]
    Payment <--> Kafka
    Seat <--> Kafka
    Notification <--> Kafka
```

> The API Gateway is part of the intended architecture, but a working gateway application is not included in the current repository structure. The diagram shows the planned gateway connection, not a confirmed running container.

## Project Structure

The main repository is organised as follows:

```text
Cinema-Booking-Microservices/
├── docker-compose.yml
├── docs/
├── frontend/
│   ├── booking-frontend/
│   ├── notification-frontend/
│   ├── payment-frontend/
│   ├── posters/
│   ├── index.html
│   └── movieCatalogue.html
├── gateway/
└── services/
    ├── user-identity/
    ├── movie-catalog/
    ├── showtime/
    ├── seat-inventory/
    ├── booking-ticket/
    ├── payment/
    └── notification/
```

Each backend service contains its own Maven project, source code, configuration, and Dockerfile.

## Prerequisites

Install the following software before starting development:

| Software | Recommended Version | Purpose |
|---|---|---|
| Docker Desktop | Latest | Run MySQL, Kafka, Kafka UI, and microservices |
| Java JDK | 21 | Run Spring Boot applications |
| Maven | 3.9+ | Build Spring Boot projects |
| Git | Latest | Version control |
| Visual Studio Code or IntelliJ IDEA | Latest | Code editor / IDE |
| Postman | Latest | Test REST APIs |

Useful download links:

- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- [Eclipse Temurin JDK 21](https://adoptium.net/temurin/releases/?version=21)
- [Git](https://git-scm.com/downloads)
- [Visual Studio Code](https://code.visualstudio.com/)
- [Postman](https://www.postman.com/downloads/)

For VS Code, the recommended extensions are:

- Extension Pack for Java
- Spring Boot Extension Pack
- Docker
- YAML (optional)

Verify the installations in a terminal:

```bash
docker --version
docker compose version
java -version
javac -version
mvn -version
git --version
```

On Windows, if Docker reports that WSL is missing, open PowerShell as Administrator and run:

```powershell
wsl --install
```

Restart Windows after the installation finishes, then open Docker Desktop and confirm that the Docker engine is running.

## Installation and Setup

### 1. Clone the repository

Clone the team's GitHub repository:

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd Cinema-Booking-Microservices
```

Replace `<YOUR_GITHUB_REPOSITORY_URL>` with the actual repository URL.

### 2. Configure environment variables

The root Docker Compose configuration reads database credentials from a `.env` file.

Create a file named `.env` in the same directory as `docker-compose.yml`:

```env
MYSQL_ROOT_PASSWORD=your_local_mysql_password
MYSQL_DATABASE=cinema_db
```

Replace the example password with your own local development password. Do not commit real passwords, tokens, or other secrets to GitHub.

The Compose configuration uses separate databases for the services, including `payment_db`, `seat_inventory_db`, `showtime_db`, `movie_catalogue_db`, `user_identity_db`, `booking_db`, and `notification_db`. The service JDBC URLs create their respective databases when the MySQL user has permission to do so.

### 3. Start shared infrastructure and services

Make sure Docker Desktop is running. From the repository root, run:

```bash
docker compose up -d --build
```

This command builds and starts the services defined in the root `docker-compose.yml`.

Check the containers:

```bash
docker compose ps
```

View logs:

```bash
docker compose logs -f
```

To view the logs for one service:

```bash
docker compose logs -f payment-service
```

Replace `payment-service` with another Compose service name when needed.

### 4. Stop the project

Stop the containers but keep persistent database and Kafka data:

```bash
docker compose down
```

To stop the containers and remove the named volumes (this deletes the persisted MySQL and Kafka data):

```bash
docker compose down -v
```

Use the second command only when you intentionally want to reset the local data.

## Environment Configuration

The root `docker-compose.yml` configures the shared infrastructure and backend containers.

| Variable | Purpose |
|---|---|
| `MYSQL_ROOT_PASSWORD` | MySQL root password |
| `MYSQL_DATABASE` | Initial database created by the MySQL container |
| `SPRING_DATASOURCE_URL` | JDBC URL used by each service |
| `SPRING_DATASOURCE_USERNAME` | MySQL username |
| `SPRING_DATASOURCE_PASSWORD` | MySQL password |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | Kafka broker address |

**Docker networking:** Containers communicate with each other using their Docker Compose service/container network addresses, for example `cinema-kafka:9092` and `cinema-mysql:3306`. When a Spring Boot service runs directly on the host computer, it normally needs host addresses such as `localhost:9092` and `localhost:3306`. Check the relevant `application.properties` before running a service outside Docker.

## Running the Project with Docker Compose

The current Compose file defines the following containers:

- Kafka and Kafka UI
- MySQL
- User & Identity Service
- Movie Catalog Service
- Showtime Management Service
- Seat Inventory Service
- Booking & Ticket Service
- Payment Service
- Notification Service

Build and start them from the repository root:

```bash
docker compose up -d --build
```

Check whether a particular service has started:

```bash
docker compose ps
docker compose logs -f user-identity-service
```

The first build may take some time because Docker needs to download base images and Maven dependencies.

### Kafka verification

Open Kafka UI in your browser:

[http://localhost:8080](http://localhost:8080)

The configured Kafka cluster name is `local`.

To check Kafka manually:

1. Open Kafka UI.
2. Select the `local` cluster.
3. Open the **Topics** page.
4. Create a topic named `test-topic` if it does not already exist.
5. Set Partitions to `1` and Replication Factor to `1`.
6. Create the topic.

Kafka uses KRaft mode in this project, so ZooKeeper is not required.

### MySQL verification

The MySQL container is exposed on:

```text
localhost:3306
```

You can connect using a MySQL client with the username `root` and the password configured in `.env`.

## Service Ports

The following ports are configured in the submitted root `docker-compose.yml`:

| Component | Container / Service | Local URL or Port |
|---|---|---|
| Kafka | `cinema-kafka` | `localhost:9092` |
| Kafka UI | `cinema-kafka-ui` | [http://localhost:8080](http://localhost:8080) |
| MySQL | `cinema-mysql` | `localhost:3306` |
| Showtime Management | `showtime-service` | `http://localhost:8081` |
| Movie Catalog | `movie-catalogue` | `http://localhost:8082` |
| Notification | `notification-service` | `http://localhost:8083` |
| Seat Inventory | `seat-inventory-service` | `http://localhost:8084` |
| Booking & Ticket | `booking-ticket-service` | `http://localhost:8085` |
| Payment | `payment-service` | `http://localhost:8086` |
| User & Identity | `user-identity-service` | `http://localhost:8087` |

These are service base URLs, not guaranteed API endpoint paths. Refer to each service's controller mappings for the available REST endpoints.

> **Important:** Port `8080` is used by Kafka UI in the current Compose file. The assignment guideline's example Postman `baseUrl` of `http://localhost:8080` should not be treated as an API Gateway address in this repository.

## Frontend

The repository includes frontend pages and assets under the `frontend/` directory. The assignment guideline specifies HTML, CSS, Bootstrap 5, and vanilla JavaScript for the user interface.

The frontend folders include:

- `booking-frontend/`
- `notification-frontend/`
- `payment-frontend/`
- Movie catalogue pages and poster images

You can serve the frontend files locally with a simple static web server. For example, open a terminal in the repository root and run:

```bash
cd frontend
python -m http.server 5500
```

Then open:

[http://localhost:5500](http://localhost:5500)

If Python is not installed, use the Live Server extension in VS Code or another static web server.

The assignment guideline requires the frontend to communicate through the API Gateway rather than calling individual microservices directly. However, the current repository does not yet contain a configured gateway application. Confirm the API base URLs in the frontend JavaScript configuration before testing frontend-to-backend integration.

## API Testing with Postman

The assignment guideline recommends using Postman to test REST APIs.

Suggested Postman setup:

1. Create a workspace named **Cinema Booking Project**.
2. Create a collection named **Cinema Booking APIs**.
3. Create an environment named **Local**.
4. Add the following variables:

| Variable | Initial Value |
|---|---|
| `baseUrl` | Set this to the base URL of the service being tested |
| `token` | Leave empty until JWT authentication is configured |

For example, to test the Movie Catalog Service, use its service URL and the actual endpoint mapping defined in its controller.

When JWT authentication is required:

1. Log in through the User & Identity Service.
2. Copy the JWT returned by the login response.
3. Set the Postman `token` environment variable.
4. Select **Authorization → Bearer Token**.
5. Enter `{{token}}`.

The exact endpoint paths and request bodies should be checked against the controllers and DTOs in each microservice.

## Main Booking Workflow

The intended customer booking flow is:

1. **User Login:** The customer registers or logs in and receives a JWT.
2. **Browse Movies:** The customer searches and selects a movie.
3. **Select Showtime:** The customer chooses a screening date, time, and cinema hall.
4. **Select Seats:** The customer selects available seats. The seats are temporarily locked for five minutes during checkout.
5. **Create Booking:** The Booking & Ticket Service creates a pending booking.
6. **Make Payment:** The customer completes a simulated payment.
7. **Confirm Booking:** If payment succeeds, the booking is confirmed and a digital ticket with a QR code is generated.
8. **Send Notification:** A booking confirmation event is published to Kafka. The Notification Service consumes the event and generates a confirmation notification.

### Payment failure scenario

If payment fails:

1. The booking remains unconfirmed or is cancelled.
2. The temporarily locked seats are released by the Seat Inventory Service.
3. A cancellation event can be published through Kafka.
4. The Notification Service can consume the event and generate a cancellation notification.

The five-minute seat lock and the complete end-to-end flow are intended behaviours from the assignment guideline. Their successful operation depends on the integration and implementation of the relevant services.

## Inter-Service Communication

### REST API

REST APIs are used for synchronous request-response communication. Examples include:

- Retrieving movie details.
- Retrieving showtime information.
- Locking selected seats.
- Communicating with another service when an immediate response is required.

### Apache Kafka

Kafka is used for asynchronous event-driven communication. Example events include:

- Booking confirmed.
- Payment failed.
- Seat released.
- Booking cancelled.

The services that publish or consume each event should use the agreed topic names and message formats. Keep these names consistent across the team.

## Git Workflow

All team members should work from the same GitHub repository.

### Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd Cinema-Booking-Microservices
```

### Create a feature branch

Each member should create a branch for their assigned task:

```bash
git checkout -b feature/your-service-name
```

### Commit and push changes

```bash
git add .
git commit -m "Add service implementation"
git push -u origin feature/your-service-name
```

### Create a Pull Request

1. Open the project repository on GitHub.
2. Create a Pull Request from your feature branch to `main`.
3. Ask another team member to review the changes.
4. Merge the Pull Request after approval.

Before starting new work, update your local `main` branch:

```bash
git checkout main
git pull origin main
```

Then create or update your feature branch.

Do not commit `.env`, passwords, JWT secrets, or other private configuration values.

## Troubleshooting

| Problem | Possible Solution |
|---|---|
| `docker` command not found | Restart the terminal and check that Docker Desktop is installed and running. |
| Docker reports a WSL error on Windows | Run PowerShell as Administrator, execute `wsl --install`, and restart Windows. |
| Docker engine is not running | Open Docker Desktop and wait until the engine is running. |
| `JAVA_HOME` is not set | Set `JAVA_HOME` to the JDK installation directory, then restart the terminal or IDE. |
| Java version is incorrect | Run `java -version` and confirm that the team is using the agreed JDK version. |
| Port is already in use | Check whether another application is using the port, then stop that application or change the port configuration. |
| A service cannot connect to MySQL | Confirm that the MySQL container is healthy and check the database URL, username, and password. |
| A service cannot connect to Kafka | Confirm that the Kafka container is running and check the bootstrap server address. Use `cinema-kafka:9092` inside Docker and normally `localhost:9092` from the host. |
| A container exits during startup | Check its logs with `docker compose logs -f <service-name>`. |
| Frontend cannot call the backend | Check the frontend API configuration, service availability, CORS settings, and whether the API Gateway has been implemented and configured. |

## Development Notes

Before the final submission, the team should verify the following integration work:

- REST API integration between the microservices.
- Kafka event publishing and consumption.
- Frontend integration with the backend through the planned API Gateway.
- Docker configuration for all required services.
- End-to-end booking and payment testing.
- Final project documentation.

### First-Time Setup Checklist

- [ ] Install Docker Desktop.
- [ ] Install Java JDK 21.
- [ ] Install Git.
- [ ] Install VS Code or IntelliJ IDEA.
- [ ] Install Postman.
- [ ] Clone the team's GitHub repository.
- [ ] Create the root `.env` file.
- [ ] Run `docker compose up -d --build`.
- [ ] Check the containers using `docker compose ps`.
- [ ] Open Kafka UI at `http://localhost:8080`.
- [ ] Confirm that the `local` Kafka cluster is visible.
- [ ] Create or verify the `test-topic`.
- [ ] Join the team's Postman workspace.
- [ ] Test the available service endpoints.
- [ ] Share a screenshot of the completed setup with the team.

---

## Contributors

Add the team members' names and responsibilities here.

| Team Member | Assigned Microservice / Responsibility |
|---|---|
| Member 1 | User & Identity Service |
| Member 2 | Movie Catalog Service |
| Member 3 | Showtime Management Service |
| Member 4 | Seat Inventory Service |
| Member 5 | Booking & Ticket Service |
| Member 6 | Payment Service |
| Member 7 | Notification Service |

---

## License

This project was developed for academic purposes as part of the Software Design and Architecture (SDA) assignment.
