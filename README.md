# SkillBridge IT: Training Management System

A microservices-based practical IT training management platform built with **Java 17**, **Spring Boot 3.3.4**, **Spring Cloud 2023.0.3**, **Spring Data JPA**, **PostgreSQL 16**, **Maven**, and **Docker**.

- **Course:** Advanced Software Engineering (`ICTS 6302`) — Master Program, Faculty of Information Technology, Islamic University of Gaza (1st Semester 2026/2027)
- **Student:** Ameera Nimer Alanqar (`220252245`)
- **Instructor:** Dr. Abdelkareem Alashqar

---

## Architecture Overview

SkillBridge IT is decomposed by business capability into **six core domain microservices** supported by **three infrastructure services**:

- **API Gateway (`8080`):** Single entry point with path-based routing (`lb://service-name`) and load balancing.
- **Discovery Server (`8761`):** Spring Cloud Netflix Eureka Server for service registration and discovery.
- **Config Server (`8888`):** Spring Cloud Config Server providing centralized configuration (`application.yml` shared properties + per-service configuration files).

Each microservice owns a private PostgreSQL database (**Database-per-Service** pattern) and communicates synchronously with other services via `@LoadBalanced RestTemplate` resolved through Eureka.

---

## Microservices & Databases

| Component | Port | Database / Notes | Core Responsibilities |
| :--- | :---: | :--- | :--- |
| `api-gateway` | `8080` | Spring Cloud Gateway | Single entry point, path-based routing to `lb://service-name`, load balancing |
| `discovery-server` | `8761` | Eureka Registry | Service registration and discovery across all microservices |
| `config-server` | `8888` | Native Config Repo | Shared `application.yml` and per-service YAML configurations |
| `user-service` | `8081` | `user_db` (`users`) | Users, roles (`TRAINEE`, `ADVISOR`, `ADMIN`), authentication |
| `program-service` | `8082` | `program_db` (`training_fields`, `training_programs`) | Training fields, training programs, advisor linking |
| `application-service` | `8083` | `application_db` (`applications`) | Trainee and advisor applications, decisions, data aggregation |
| `assignment-service` | `8084` | `assignment_db` (`assignments`, `submissions`) | Assignments, publishing, submissions, grading, feedback |
| `meeting-service` | `8085` | `meeting_db` (`meetings`) | Meeting requests, schedule conflict check, decisions |
| `notification-service` | `8086` | `notification_db` (`notifications`) | Notifications and simulated email dispatch |
| `postgres` | `5432` | PostgreSQL 16 (`init-databases.sql`) | Hosts isolated databases for each microservice |

---

## Gateway Routing Rules

| Path Prefix | Routed To |
| :--- | :--- |
| `/api/users/**`, `/api/auth/**` | `lb://user-service` |
| `/api/fields/**`, `/api/programs/**` | `lb://program-service` |
| `/api/applications/**` | `lb://application-service` |
| `/api/assignments/**`, `/api/submissions/**` | `lb://assignment-service` |
| `/api/meetings/**` | `lb://meeting-service` |
| `/api/notifications/**` | `lb://notification-service` |

---

## Project Structure

```text
skillbridge-microservices/
├── api-gateway/
├── application-service/
├── assignment-service/
├── config-server/
├── discovery-server/
├── docker/
│   └── init-databases.sql
├── meeting-service/
├── notification-service/
├── program-service/
├── user-service/
├── .gitignore
├── docker-compose.yml
└── README.md
