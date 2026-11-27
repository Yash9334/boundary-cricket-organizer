# Boundary — Campus Cricket Organizer

A full-stack cricket match organizer for campus leagues. The responsive React interface includes a season overview, fixture calendar, team directory and standings. Spring Boot provides the login and match APIs. The Docker build packages the React app into the Spring Boot service, so the deployed site and API share one Render web service.

## Live deployment

**Render URL:** Pending deployment. This project folder is not connected to a GitHub repository or Render service yet, so a working public URL cannot be listed until it is deployed. After deployment, replace this line with the public `https://…onrender.com` URL and push the updated README to GitHub.

Render blueprint: [`render.yaml`](render.yaml). The service uses `/api/health` for its health check. On the free plan, the service may take a little time to wake after being idle.

## Demo login credentials

Use the sign-in button in the app. These demo accounts are also accepted by `POST /api/auth/login`:

| User role | Username | Password | Access |
| --- | --- | --- | --- |
| Admin | `admin` | `admin123` | Manage fixtures in the demo interface |
| Student | `student` | `student123` | View the league and fixtures |

These are demonstration credentials for a student project. Change them and add persistent storage and production-grade authentication before using the service with real users or sensitive data.

## Run locally

Requirements: Node.js 20.19+ (or 22.12+) and Java 21 with Maven 3.9+.

1. Start Spring Boot from `backend/` with `mvn spring-boot:run` (API at `http://localhost:8080`).
2. In another terminal at the project root, run `npm install` and `npm run dev` (UI at `http://localhost:5173`).
3. The Vite development server proxies `/api` to port 8080. For a quick local demo, the interface includes fallback sample data if the API is unavailable.

To build only the frontend, run `npm run build`; the output is written to `dist/`.

## Deploy to Render

1. Push this project to a GitHub repository.
2. In Render, create a Blueprint deployment from that repository and apply `render.yaml`.
3. Wait for the service health check at `/api/health` to pass, then open the `onrender.com` URL shown in the service dashboard.
4. Replace the pending URL above with that URL, commit and push the README update.

The Dockerfile builds the React assets and includes them in the Spring Boot jar. The starter version stores match data in memory, so newly created fixtures reset when the service restarts. Add a database for durable match data.

## API

- `GET /api/health` — service health
- `POST /api/auth/login` — demo role login
- `GET /api/matches` — list fixtures
- `POST /api/matches` — create a fixture
- `PUT /api/matches/{id}` — update a fixture
- `DELETE /api/matches/{id}` — remove a fixture
