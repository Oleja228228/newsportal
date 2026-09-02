# News Portal

A full-stack news portal built with **Java 21** and **Spring Boot**.

The project provides news management, categories, user authentication, role-based access control, pagination, search, REST API, and Dockerized PostgreSQL.

## Features

* User registration and authentication
* Role-based access control
* News CRUD operations
* News authors
* Multiple categories for news
* Search by title and content
* Filtering by category
* Pagination
* Request validation
* Global exception handling
* Password encryption with BCrypt
* REST API
* Swagger / OpenAPI
* Static frontend with HTML, CSS and JavaScript
* Docker support
* PostgreSQL running in Docker Compose

## Tech Stack

### Backend

* Java 21
* Spring Boot 4.1
* Spring Web MVC
* Spring Data JPA
* Spring Security
* Hibernate ORM
* PostgreSQL 18
* Lombok
* Maven

### Frontend

* HTML5
* CSS3
* JavaScript

### Tools

* IntelliJ IDEA
* Git
* GitHub
* Docker
* Docker Compose
* Swagger / OpenAPI

## Project Structure

```text
news-portal/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/newsportal/news_portal/
|   |   |       ├──config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── mapper/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── pages/
│   │       │   │   ├── admin/
│   │       │   │   ├── error/
│   │       │   │   ├── home/
│   │       │   │   ├── login/
│   │       │   │   ├── news/
│   │       │   │   ├── profile/
│   │       │   │   └── register/
│   │       │   └── shared/
│   │       │       ├── css/
│   │       │       └── js/
│   │       └── application.properties
│   │
│   └── test/
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── .gitignore
└── README.md
```

## REST API

### News

```text
GET    /news
GET    /news/{id}
POST   /news
PUT    /news/{id}
DELETE /news/{id}
```

### Categories

```text
GET    /categories
GET    /categories/{id}
POST   /categories
PUT    /categories/{id}
DELETE /categories/{id}
```

### Users

```text
POST   /users
GET    /users
GET    /users/me
PUT    /users/{id}/role
```

## Search and Filtering

The /news endpoint supports:

* pagination
* search by title and content
* filtering by category
* combining search and category filtering

Example:


GET /news?page=0&size=9&search=java&categoryId=1


## Swagger

Swagger UI:

http://localhost:8081/swagger-ui/index.html

OpenAPI specification:

http://localhost:8081/v3/api-docs

## Running Locally

### Requirements

* JDK 21
* Maven
* PostgreSQL 18

Configure the database connection in your local configuration.

Example:

spring.datasource.url=jdbc:postgresql://localhost:5432/news_portal
spring.datasource.username=postgres
spring.datasource.password=your_password

Run the application:

.\mvnw.cmd spring-boot:run


The application will be available at:

http://localhost:8081

## Running with Docker

The project includes:

* Dockerfile
* docker-compose.yml

Docker Compose starts:

* Spring Boot application
* PostgreSQL 18

Run:


docker compose up --build


Application:


http://localhost:8081


Swagger:

http://localhost:8081/swagger-ui/index.html

## Purpose

This project was created as a practical project for learning and applying:

* Java
* Spring Boot
* Spring MVC
* Spring Data JPA
* Spring Security
* PostgreSQL
* REST API design
* Docker
* Docker Compose
* Git and GitHub
* Frontend and backend integration

## Author

**Oleg Roslik**

GitHub: [Oleja228228](https://github.com/Oleja228228)
