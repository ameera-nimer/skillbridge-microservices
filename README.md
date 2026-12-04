# SkillBridge IT – Microservices (Spring Boot + Spring Cloud + Docker)

Running Project – Advanced Software Engineering (ICTS 6302), Islamic University of Gaza.

## Architecture
| Component | Port | Role |
|---|---|---|
| discovery-server | 8761 | Eureka service registry |
| config-server | 8888 | Spring Cloud Config (native, `configurations/*.yml`) |
| api-gateway | 8080 | Spring Cloud Gateway – single entry point |
| user-service | 8081 | Users (trainee / advisor / admin), login – `user_db` |
| program-service | 8082 | Training fields & programs – `program_db` |
| application-service | 8083 | Trainee / advisor applications – `application_db` |
| assignment-service | 8084 | Assignments, submissions, grades – `assignment_db` |
| meeting-service | 8085 | Meeting requests with conflict check – `meeting_db` |
| notification-service | 8086 | Notifications & (simulated) e-mails – `notification_db` |

Every business service owns its own PostgreSQL database (database-per-service) and talks to
other services only through REST using a `@LoadBalanced RestTemplate` resolved by Eureka.

## Run with Docker Desktop
```bash
docker compose up --build
```
Open Eureka: http://localhost:8761 — all calls go through the gateway: http://localhost:8080

Seeded users (password `123456`): mohammad@skillbridge.it (ADMIN), sara@skillbridge.it (ADVISOR, id 2), ahmad@skillbridge.it (TRAINEE, id 3).

## Try it (through the gateway)
```bash
# login
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' -d '{"email":"ahmad@skillbridge.it","password":"123456"}'
# create field + program (program-service calls user-service to verify the advisor)
curl -X POST localhost:8080/api/fields -H 'Content-Type: application/json' -d '{"name":"Web Development"}'
curl -X POST localhost:8080/api/programs -H 'Content-Type: application/json' -d '{"title":"Spring Boot Bootcamp","fieldId":1,"advisorId":2,"capacity":20}'
# trainee applies (application-service calls user-service + program-service)
curl -X POST localhost:8080/api/applications -H 'Content-Type: application/json' -d '{"applicantType":"TRAINEE","applicantId":3,"programId":1,"skills":"Java"}'
curl localhost:8080/api/applications/1/details
curl -X PUT localhost:8080/api/applications/1/decision -H 'Content-Type: application/json' -d '{"status":"ACCEPTED"}'
# meeting request with conflict check
curl -X POST localhost:8080/api/meetings -H 'Content-Type: application/json' -d '{"traineeId":3,"advisorId":2,"topic":"Career advice","startTime":"2027-01-10T10:00:00","durationMinutes":30}'
curl -X PUT localhost:8080/api/meetings/1/decision -H 'Content-Type: application/json' -d '{"status":"ACCEPTED"}'
# assignment: create, publish, submit, grade
curl -X POST localhost:8080/api/assignments -H 'Content-Type: application/json' -d '{"programId":1,"advisorId":2,"title":"REST API","openAt":"2026-01-01T00:00:00","dueAt":"2027-12-31T23:59:00"}'
curl -X PUT localhost:8080/api/assignments/1/publish
curl -X POST localhost:8080/api/submissions -H 'Content-Type: application/json' -d '{"assignmentId":1,"traineeId":3,"solutionUrl":"https://github.com/ahmad/rest"}'
curl -X PUT localhost:8080/api/submissions/1/grade -H 'Content-Type: application/json' -d '{"grade":92,"feedback":"Great work"}'
curl localhost:8080/api/notifications/user/3
```

## Run locally without Docker
Start PostgreSQL with the databases in `docker/init-databases.sql`, then start in order:
discovery-server → config-server → the six services → api-gateway (`mvn spring-boot:run` in each folder).
