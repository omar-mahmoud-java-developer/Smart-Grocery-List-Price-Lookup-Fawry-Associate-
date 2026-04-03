# Smart Grocery

## 👋 Welcome

Hello Fawry Team 👋

First of all, thank you for this opportunity. I really enjoyed working on this task.

Before diving into the project, let me quickly introduce myself.

## 👨‍💻 About Me

Hi, I'm Omar Qenawy, a Senior Java Backend Developer who enjoys building clean, scalable systems
and turning real-world problems into production-ready solutions.

I care about:

- Writing clean and maintainable code
- Designing solid backend architectures

This project reflects how I approach engineering: structured, practical, and focused on real use
cases.

## 📌 Profile

- Name: Omar Qenawy
- Title: Senior Java Backend Developer
- Email: omarqenawy1212@gmail.com
- LinkedIn: https://www.linkedin.com/in/omar-qenawy12

## Project Summary

Smart Grocery is a full-stack grocery management app built with Spring Boot, Angular, and
PostgreSQL.

- Admin searches products from TheMealDB and imports them into the system
- Users browse approved products and manage a shopping list
- JWT authentication is used for secure role-based access

## Tech Stack

- Backend: Spring Boot, Spring Security, Spring Data JPA, WebClient
- Frontend: Angular 21, Angular Material
- Database: PostgreSQL
- Authentication: JWT
- External API: TheMealDB

## Project Structure

```text
fawry/
├── backend/
├── frontend/
└── README.md
```

## How To Install

### Backend

```bash
cd backend
mvn clean install -DskipTests
```

### Frontend

```bash
cd frontend
npm install
```

## Database Integration

The backend connects to PostgreSQL using `backend/src/main/resources/application.yml`.

Default config:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/grocery_db
    username: postgres
    password: 1234
```

Create the database:

```sql
CREATE DATABASE grocery_db;
```

Optional user:

```sql
CREATE USER grocery_user WITH PASSWORD 'grocery_pass';
GRANT ALL PRIVILEGES ON DATABASE grocery_db TO grocery_user;
```

Hibernate uses `ddl-auto: update`, so tables are created automatically on startup.

## How To Run

Run the backend:

```bash
cd backend
mvn spring-boot:run
```

Run the frontend:

```bash
cd frontend
npm start
```

URLs:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`

## Seeded Accounts

- Admin: `admin@grocery.com` / `Admin@123`
- User: `user@grocery.com` / `User@123`

## How To Build

Build backend:

```bash
cd backend
mvn -DskipTests package
```

Build frontend:

```bash
cd frontend
npm run build
```

Verified locally:

- `mvn -q -DskipTests package`
- `npm run build`

## How Frontend Links With Backend

Angular is connected to the backend through:

- `frontend/src/environments/environment.ts`
- `frontend/src/environments/environment.prod.ts`

Configured API base URL:

```ts
apiUrl: 'http://localhost:8080/api'
```

Flow:

- Angular services call `/api/...`
- `auth.interceptor.ts` adds the JWT token to requests
- `auth.guard.ts` protects frontend routes by role
- Spring Security protects backend endpoints
- CORS allows requests from `http://localhost:4200`

## Main API Endpoints

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/admin/search?q=chicken`
- `POST /api/admin/products`
- `GET /api/admin/products`
- `GET /api/user/products`
- `GET /api/user/products/{id}`
- `GET /api/user/shopping-list`
- `POST /api/user/shopping-list/items`

## Notes

- Product search is powered by TheMealDB
- Imported products are stored in PostgreSQL
- Frontend production build works, with a bundle budget warning from Angular

Looking forward to your feedback 🚀
