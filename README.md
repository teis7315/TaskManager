# TaskMaster — Full Stack Task Manager

## Quick start (Docker)

```bash
git clone <your-repo-url>
cd taskmaster
docker-compose up --build
```

| Service  | URL                    |
|----------|------------------------|
| Frontend | http://localhost       |
| Backend  | http://localhost:8080  |
| MariaDB  | localhost:3306         |

---

## Project structure

```
taskmaster/
├── docker-compose.yml
├── frontend/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── index.html
│   ├── style.css
│   ├── app.js          ← all UI logic (Vanilla JS)
│   └── api.js          ← all fetch calls (single source of truth)
└── backend/
    ├── Dockerfile
    ├── pom.xml
    └── src/
        ├── main/java/com/taskmaster/
        │   ├── TaskmasterApplication.java
        │   ├── config/        CorsConfig.java
        │   ├── controller/    TaskController.java, CommentController.java
        │   ├── dto/           TaskDTO.java, CommentDTO.java
        │   ├── exception/     ResourceNotFoundException.java, GlobalExceptionHandler.java
        │   ├── mapper/        TaskMapper.java, CommentMapper.java
        │   ├── model/         Task.java, Comment.java, Priority.java, Status.java
        │   ├── pattern/       StatusTransitionValidator.java   ← Strategy pattern
        │   ├── repository/    TaskRepository.java, CommentRepository.java
        │   └── service/       TaskService.java, TaskServiceImpl.java,
        │                      CommentService.java, CommentServiceImpl.java
        └── test/java/com/taskmaster/service/
            ├── TaskServiceImplTest.java
            └── StatusTransitionValidatorTest.java
```

---

## Architecture & design decisions

### Layered architecture
```
Controller → Service (interface + impl) → Repository → DB
```
Each layer only talks to the layer directly below it (Law of Demeter).

### Design pattern — Strategy
`StatusTransitionValidator` encapsulates the rules for valid task status
transitions (TODO→IN_PROGRESS→DONE). This keeps the rule out of the service
and makes it trivial to change without touching anything else.

### SOLID applied
- **S** — each class has one job (mapper maps, validator validates, service orchestrates)
- **O** — new features (e.g. email notifications) can be added without changing existing classes
- **L** — `TaskServiceImpl` is a proper substitute for `TaskService`
- **I** — `TaskService` and `CommentService` are separate, focused interfaces
- **D** — controllers depend on interfaces, not concrete service implementations

### DRY
- All fetch logic lives in `api.js`; no duplicated URL strings across the frontend
- `TaskMapper` is the single place that converts between `Task` ↔ `TaskDTO`

---

## API endpoints

| Method | Endpoint                              | Description              |
|--------|---------------------------------------|--------------------------|
| GET    | /api/tasks                            | List all tasks           |
| GET    | /api/tasks?status=TODO                | Filter by status         |
| GET    | /api/tasks?priority=HIGH              | Filter by priority       |
| GET    | /api/tasks/{id}                       | Get one task             |
| POST   | /api/tasks                            | Create task              |
| PUT    | /api/tasks/{id}                       | Update task              |
| DELETE | /api/tasks/{id}                       | Delete task              |
| GET    | /api/tasks/{taskId}/comments          | List comments            |
| POST   | /api/tasks/{taskId}/comments          | Add comment              |
| DELETE | /api/tasks/{taskId}/comments/{id}     | Delete comment           |

---

## Running tests

```bash
cd backend
./mvnw test
```

Tests cover:
- All `TaskServiceImpl` methods (happy path + error cases)
- All `StatusTransitionValidator` transitions

---

## Environment variables (set in docker-compose.yml)

| Variable                        | Default                              |
|---------------------------------|--------------------------------------|
| SPRING_DATASOURCE_URL           | jdbc:mariadb://db:3306/taskmaster    |
| SPRING_DATASOURCE_USERNAME      | taskuser                             |
| SPRING_DATASOURCE_PASSWORD      | taskpassword                         |
| SPRING_JPA_HIBERNATE_DDL_AUTO   | update                               |

Data is persisted in the `db_data` Docker volume — survives container restarts.
