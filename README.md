# Restaurant Management System

A web-based Restaurant Management System developed using Angular, Spring Boot and MySQL. The application provides a simple interface for managing restaurant reservations, customers, dining tables and menu information.

## Technologies Used

Frontend
- Angular
- TypeScript
- HTML
- CSS
- Bootstrap (if included in the project)

Backend
- Java 17
- Spring Boot
- Maven
- Spring Data JPA
- Hibernate

Database
- MySQL 8

## Project Structure

```text
Restaurant_Management_System/
│
├── restaurant-backend/
│   ├── src/
│   ├── db/
│   ├── postman/
│   ├── pom.xml
│   └── README.md
│
├── restaurant-ui/
│   ├── src/
│   ├── package.json
│   ├── package-lock.json
│   ├── angular.json
│   └── README.md
│
└── README.md
```

## Features

- **Reservation Management:** Create, view, update, cancel and manage reservations.
- **Customer Management:** Add, view, edit and delete customer information.
- **Dining Table Management:** Manage tables, seating capacity and table status.
- **Menu Category Management:** Organise menu items into categories.
- **Menu Management:** Add and manage menu items, prices and availability.
- **Table Availability:** Check table availability for a selected date and time.
- **Reservation Status:** Check in customers, complete reservations and cancel bookings.

## Prerequisites

Install the following before running the application:

- Java JDK 17 or later
- Apache Maven 3.8 or later
- Node.js 18.19 or later
- npm
- MySQL 8
- Visual Studio Code (or another code editor)

## Database Configuration

1. Start your MySQL server.
2. Open the backend project.
3. Navigate to:

```text
restaurant-backend/src/main/resources/application.properties
```

4. Configure your MySQL username and password.

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/restaurant_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

The database `restaurant_db` is created automatically if it does not already exist and the MySQL user has permission.

SQL scripts and sample data are available in the backend `db` folder.

## Running the Backend

1. Open a terminal in the `restaurant-backend` directory.
2. Run:

```bash
mvn spring-boot:run
```

3. The Spring Boot application runs at:

```text
http://localhost:8080
```

## Running the Frontend

1. Open another terminal in the `restaurant-ui` directory.
2. Install the dependencies:

```bash
npm install
```

3. Start the Angular development server:

```bash
npm start
```

4. Open the application in your browser:

```text
http://localhost:4200
```

The frontend uses the configured Angular development proxy to communicate with the backend.

**Note:** Both the frontend and backend must be running simultaneously. MySQL must also be running.

## API

The backend exposes REST APIs under the `/api` prefix.

Main API resources include:

- `/api/customers`
- `/api/dining-tables`
- `/api/reservations`
- `/api/menu-categories`
- `/api/menu-items`

The Postman collection is available in the backend `postman` directory for API testing.

## Running the Application

The application follows this architecture:

```text
Angular Frontend
       |
       | HTTP Requests
       |
Spring Boot Backend
       |
       | Spring Data JPA
       |
    MySQL Database
```

## Author

Developed as a Restaurant Management System project- by
Sahana MS,
Syeda Hajira Jameel,
Angel Gupta,
Smirti Mishra