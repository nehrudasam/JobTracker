# Job Application Tracker

Full-stack job application tracker built with **React + Vite**, **Spring Boot 3 (Java 17+)**, and **MySQL** (also supports PostgreSQL or H2 for zero-setup local testing).

## Project Structure

```text
JobTracker/
├── backend/                  # Spring Boot 3.4 REST API (Maven + Dockerfile)
│   ├── src/main/java/com/jobtracker/
│   │   ├── config/CorsConfig.java
│   │   ├── controller/HealthController.java
│   │   ├── controller/JobApplicationController.java
│   │   ├── entity/JobApplication.java
│   │   ├── exception/GlobalExceptionHandler.java
│   │   ├── exception/ResourceNotFoundException.java
│   │   ├── repository/JobApplicationRepository.java
│   │   └── service/JobApplicationService.java
│   ├── src/main/resources/application.properties
│   ├── src/main/resources/application-h2.properties
│   ├── Dockerfile
│   └── pom.xml
├── frontend/                 # React 18 + Vite 5 UI
│   ├── src/App.jsx
│   ├── src/main.jsx
│   ├── src/style.css
│   ├── vercel.json
│   └── package.json
├── database/job_tracker.sql  # MySQL schema
└── render.yaml               # Render Blueprint for cloud deployment
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/` | API info & status |
| `GET` | `/api/health` | Service + database connectivity check |
| `GET` | `/api/applications` | List all applications (newest first) |
| `GET` | `/api/applications/{id}` | Get one application (`404` if missing) |
| `POST` | `/api/applications` | Create application (`201 Created`) |
| `PUT` | `/api/applications/{id}` | Update application |
| `DELETE` | `/api/applications/{id}` | Delete application (`204 No Content`) |

## Local Development

### Backend (with MySQL)
```bash
cd backend
export DB_URL="jdbc:mysql://localhost:3306/job_tracker_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="your_password"
mvn spring-boot:run
```

### Backend (zero-setup with H2)
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

### Frontend
```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

## Production Environment Variables

### Backend
- `PORT` (default `8080`)
- `DB_URL` (JDBC URL, e.g., `jdbc:mysql://<host>:<port>/<db>?sslMode=REQUIRED`)
- `DB_USERNAME`
- `DB_PASSWORD`
- `CORS_ALLOWED_ORIGINS` (comma-separated origins/patterns, e.g., `https://your-app.vercel.app`)
- `JPA_DDL_AUTO` (default `update`)

### Frontend
- `VITE_API_URL` (deployed backend URL without trailing slash)
