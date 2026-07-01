# AgriRent 🌾

An agricultural equipment rental platform that connects farmers and agri-businesses to list, discover, and rent farming equipment.

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- **Frontend:** Thymeleaf, HTML/CSS
- **Database:** SQLite
- **Build Tool:** Maven
- **Other:** Lombok, iTextPDF

## Features

- User registration & login (farmers and agri-businesses)
- List and manage agricultural equipment (tractors, harvesters, balers, cultivators, etc.)
- Browse and rent available equipment
- Rental management (create, track, manage rentals)
- Payment tracking (cash / UPI)
- Reports dashboard


## Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+

### Run the Application

```bash
cd agrirent_java
mvn spring-boot:run
```

The app will start at `http://localhost:9090`

### Default Sample Data

On first run (dev profile), the app seeds sample users and equipment automatically.

| Username | Password | Type |
|---|---|---|
| rajesh_farmer | password123 | farmer |
| priya_agri | password123 | business |
| amit_ranch | password123 | farmer |
| sunita_coop | password123 | business |
| vikram_fields | password123 | farmer |

## Project Structure

```
agrirent_java/
├── src/main/java/com/agrirent/
│   ├── config/          # Security configuration
│   ├── controller/      # MVC controllers
│   ├── model/           # JPA entities (User, Equipment, Rental)
│   ├── repository/      # Spring Data repositories
│   ├── service/         # Business logic
│   └── AgriRentApplication.java
└── src/main/resources/
    ├── templates/       # Thymeleaf HTML templates
    ├── static/          # Static assets & file uploads
    └── application.properties
```

## Configuration

Key settings in `application.properties`:

| Property | Value |
|---|---|
| Server port | `9090` |
| Database | `agrirent.db` (SQLite) |
| Max file upload | `10MB` |
| Upload directory | `src/main/resources/static/uploads/transactions` |
