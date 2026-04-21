# Twine — Twitter-like Application with Microservices & Auth0

> **TDSE — Transformaciones Digitales | Escuela Colombiana de Ingeniería Julio Garavito**

A simplified Twitter-like platform that lets authenticated users create short posts (≤ 140 characters) visible in a single public stream. The project starts as a **Spring Boot monolith**, then evolves into **three independent AWS Lambda microservices**, all secured with **Auth0**.

---

## Integrantes

- Juan Felipe Rangel Rodriguez
- Santiago Suarez Puchigay
- William Camilo Hernandez Deaza

## Table of Contents

1. [Project Description](#1-project-description)
2. [Architecture](#2-architecture)
3. [Tech Stack](#3-tech-stack)
4. [Modules](#4-modules)
5. [API Endpoints (Monolith)](#5-api-endpoints-monolith)
6. [Swagger / OpenAPI Documentation](#6-swagger--openapi-documentation)
7. [Auth0 Security](#7-auth0-security)
8. [Frontend — Why Not S3?](#8-frontend--why-not-s3)
9. [Local Setup](#9-local-setup)
10. [Tests](#10-tests)
11. [Deployment](#11-deployment)
12. [Video Demo](#12-video-demo)

---

## 1. Project Description

Twine is a micro-blogging platform inspired by Twitter. Users authenticate through Auth0, create posts of up to 140 characters, react to others' posts (likes, comments, reposts), and browse a single public stream. The system went through two architectural stages:

| Stage | Description |
|---|---|
| **Monolith** | Single Spring Boot 3 application with MongoDB, exposing a full REST API documented with Swagger/OpenAPI |
| **Microservices** | Three independent services (User, Posts, Stream) deployed as AWS Lambda functions behind API Gateway |

---

## 2. Architecture

### 2.1 Monolith Architecture

```
┌──────────────────────────────────────────────────────────────────┐
│                         Twine Monolith                           │
│                      Spring Boot 3 + MongoDB                     │
│                                                                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────────┐   │
│  │  UserModule  │  │  PostModule  │  │    StreamModule      │   │
│  │ /api/users   │  │  /api/posts  │  │    /api/stream       │   │
│  │ /api/me      │  │  /api/posts  │  │  (public, paginated) │   │
│  └──────────────┘  │  /{id}/like  │  └──────────────────────┘   │
│                    │  /{id}/repost│                              │
│                    │  /{id}/cmt   │                              │
│                    └──────────────┘                              │
│                                                                  │
│  Auth: Spring Security OAuth2 Resource Server (JWT / Auth0)      │
│  Docs: SpringDoc OpenAPI 2 → /swagger-ui.html                    │
└──────────────────────────────────────────────────────────────────┘
         ▲ JWT Bearer Token (Auth0)
         │
┌────────┴───────┐
│    Auth0       │  SPA client + API audience + JWT issuance
└────────────────┘
```

### 2.2 Microservices Architecture (AWS)

```
                        ┌──────────────┐
                        │    Auth0     │
                        │  (Identity)  │
                        └──────┬───────┘
                               │ JWT
         ┌─────────────────────┼─────────────────────┐
         ▼                     ▼                     ▼
┌─────────────────┐  ┌─────────────────┐  ┌──────────────────┐
│  API Gateway    │  │  API Gateway    │  │  API Gateway     │
│  User Service   │  │  Post Service   │  │  Stream Service  │
│  (Lambda)       │  │  (Lambda)       │  │  (Lambda)        │
│                 │  │                 │  │                  │
│ /api/me         │  │ /api/posts      │  │ /api/stream      │
│ /api/users/sync │  │ /api/posts/{id} │  │ (aggregates data │
└────────┬────────┘  │   /like /repost │  │  from Post &     │
         │           │   /comments     │  │  User services)  │
         │           └────────┬────────┘  └──────────────────┘
         │                    │
         ▼                    ▼
   ┌──────────┐         ┌──────────┐
   │ MongoDB  │         │ MongoDB  │
   │  (Users) │         │  (Posts) │
   └──────────┘         └──────────┘
```

> **Architecture diagram** (evolution from monolith → microservices + Auth0 security flow):
>
> ![Architecture Diagram](imgs/Arquitectura1.png)
> ![Architecture Diagram](imgs/Arquitectura2.png)

---

## 3. Tech Stack

| Layer | Technology |
|---|---|
| **Backend (Monolith)** | Java 21, Spring Boot 3.5, Spring Security OAuth2, Spring Data MongoDB |
| **API Documentation** | SpringDoc OpenAPI 2.8 (Swagger UI) |
| **Backend (Microservices)** | Java 21, Spring Boot 3 (AWS Lambda adapter) |
| **Frontend** | Next.js 16, React 19, TypeScript, Tailwind CSS, shadcn/ui |
| **Auth** | Auth0 (SPA + API, JWT RS256) |
| **Database** | MongoDB |
| **Cloud** | AWS Lambda, AWS API Gateway |
| **Testing** | JUnit 5, Mockito, Spring MockMvc (backend) · Vitest, Testing Library (frontend) |

---

## 4. Modules

```
TwineComplete/
├── Twine-Monolitic/          # Spring Boot monolith (full API + Swagger)
├── PostServices-Twine-/      # Post microservice (AWS Lambda)
├── twine-user-service/       # User microservice (AWS Lambda)
├── twineStream/              # Stream microservice (AWS Lambda, aggregates)
└── Twine-FrontEnd/           # Next.js frontend (Auth0 SDK)
```

---

## 5. API Endpoints (Monolith)

### Users

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/users/sync` | Required | Create/update local profile from Auth0 JWT |
| `GET` | `/api/me` | Required | Get the current authenticated user's profile |

### Posts

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/posts` | Required | Create a new post (≤ 140 chars) |
| `GET` | `/api/posts` | Required | List all posts |
| `GET` | `/api/posts/{id}` | **Public** | Get a single post by ID |
| `GET` | `/api/posts/user/{userId}` | Required | Get all posts by a user |
| `PUT` | `/api/posts/{id}` | Required | Edit a post (owner only) |
| `DELETE` | `/api/posts/{id}` | Required | Delete a post (owner only) |

### Post Interactions

| Method | Path | Auth | Description |
|---|---|---|---|
| `POST` | `/api/posts/{postId}/like` | Required | Like a post |
| `DELETE` | `/api/posts/{postId}/like` | Required | Unlike a post |
| `GET` | `/api/posts/{postId}/comments` | Required | Get comments on a post |
| `POST` | `/api/posts/{postId}/comments` | Required | Add a comment |
| `POST` | `/api/posts/{postId}/repost` | Required | Repost |
| `DELETE` | `/api/posts/{postId}/repost` | Required | Undo repost |

### Stream

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/api/stream` | **Public** | Paginated feed of all posts with author info |

---

## 6. Swagger / OpenAPI Documentation

The monolith exposes a fully annotated OpenAPI 3 specification via **SpringDoc**.

| URL | Description |
|---|---|
| `/swagger-ui.html` | Interactive Swagger UI |
| `/v3/api-docs` | Raw OpenAPI JSON |

>
> **Screenshot / OpenAPI export:**
>
>
> ![Swagger UI 1](imgs/Swagger1.png)
> ![Swagger UI 2](imgs/Swagger2.png)
> ![Swagger UI 3](imgs/Swagger3.png)

All endpoints are documented with:
- Summary and description
- Request/response schemas
- JWT Bearer security requirements
- HTTP status codes and their meanings

---

## 7. Auth0 Security

### Configuration

| Component | Auth0 Setting |
|---|---|
| **SPA Application** | Next.js frontend registered as Single Page Application |
| **API** | Twine API with a dedicated Audience |
| **Token type** | RS256 JWT (access token) |
| **Resource server** | Spring Boot validates issuer URI + audience claim |

### Security Rules (Monolith)

```
Public (no JWT required):
  GET  /api/stream
  GET  /api/posts/{id}
  GET  /swagger-ui/**
  GET  /v3/api-docs/**

Protected (valid JWT required):
  ALL other endpoints
```

### Environment Variables

Create `Twine-Monolitic/src/main/resources/.env.properties` (never commit this file):

```properties
AUTH0_ISSUER_URI=https://YOUR-DOMAIN.auth0.com/
AUTH0_JWK_SET_URI=https://YOUR-DOMAIN.auth0.com/.well-known/jwks.json
AUTH0_AUDIENCE=YOUR_API_AUDIENCE
MONGO_URI=mongodb://localhost:27017/twine
```

---

## 8. Frontend — Why Not S3?

The frontend is built with **Next.js** and uses the **`@auth0/nextjs-auth0`** SDK (`v4`), which relies on **server-side session management**: HTTP-only cookies, server-side token storage, and server-rendered callback routes such as `/auth/login` and `/auth/callback`.

Amazon S3 static website hosting only serves static files — it cannot run a Node.js server. Because the Auth0 Next.js SDK **requires a running server** to:

- Handle the `/auth/login` redirect
- Process the authorization callback and exchange the authorization code for tokens
- Store session tokens securely in HTTP-only cookies (never exposed to the browser)
- Perform silent token refresh server-side

...hosting this frontend on S3 is **not possible without losing the security guarantees** the SDK provides. Stripping it down to a purely static bundle and switching to the Auth0 SPA JS SDK would expose access tokens to the browser and remove the HTTP-only cookie protection.


---

## 9. Local Setup

### Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+ and pnpm
- MongoDB (local instance or Atlas URI)
- Auth0 account with a configured SPA application and API

### Run the Monolith

```bash
cd Twine-Monolitic

# Fill in credentials
cp src/main/resources/.env.properties.example src/main/resources/.env.properties
# Edit the file with your Auth0 and MongoDB values

./mvnw spring-boot:run
```

The API is available at `http://localhost:8080`.  
Swagger UI: `http://localhost:8080/swagger-ui.html`

### Run the Frontend

```bash
cd Twine-FrontEnd

pnpm install

# Create environment file
cp .env.local.example .env.local
# Fill in: AUTH0_SECRET, AUTH0_BASE_URL, AUTH0_ISSUER_BASE_URL,
#          AUTH0_CLIENT_ID, AUTH0_CLIENT_SECRET, NEXT_PUBLIC_API_URL

pnpm dev
```

Frontend runs at `http://localhost:3000`.

### Run a Microservice Locally

```bash
# Example: User Service
cd twine-user-service
./mvnw spring-boot:run
```

> Each microservice reads the same `AUTH0_*` and `MONGO_URI` environment variables.

---

## 10. Tests

All tests are located in the **monolith module** (`Twine-Monolitic/src/test`).

### Test Coverage

| Test Class | Type | What it covers |
|---|---|---|
| `PostControllerTest` | Controller (MockMvc) | CRUD endpoints, auth enforcement (201/401/403/404) |
| `UserInteractionControllerTest` | Controller (MockMvc) | Like, unlike, comment, repost flows |
| `StreamControllerTest` | Controller (MockMvc) | Paginated public stream endpoint |
| `UserControllerTest` | Controller (MockMvc) | `/api/users/sync` and `/api/me` |
| `PostServiceImplTest` | Unit | Post creation, editing, deletion, retrieval |
| `UserActionsServiceImplTest` | Unit | Like/unlike, comment, repost business logic |
| `StreamServiceImplTest` | Unit | Stream aggregation and pagination |
| `UserServiceTest` | Unit | User sync and profile retrieval |
| `TwineApplicationTests` | Integration | Spring context loads successfully |

### Run Tests

```bash
cd Twine-Monolitic
./mvnw test
```

> **Test report:**
>
>
> ![Test Results](imgs/BackTest.png)
> ![Test Results Front](imgs/FrontTest.png)

---

## 11. Deployment

### Microservices on AWS Lambda

Each microservice (`PostServices-Twine-`, `twine-user-service`, `twineStream`) is packaged as a JAR with the AWS Lambda adapter and deployed via API Gateway.

```bash
# Build the deployment artifact (example: Post Service)
cd PostServices-Twine-
./mvnw package -DskipTests

# Upload to AWS Lambda
aws lambda update-function-code \
  --function-name twine-post-service \
  --zip-file fileb://target/postService-0.0.1-SNAPSHOT.jar
```

Environment variables required per Lambda function (set in the Lambda configuration console or AWS Secrets Manager):

```
AUTH0_ISSUER_URI
AUTH0_JWK_SET_URI
AUTH0_AUDIENCE
MONGO_URI
```

---

## 12. Video Demo

> _(Embed or link your video demonstration here. Recommended length: 5–8 minutes.)_
>
> The video covers:
> - Login and logout with Auth0
> - Creating posts and viewing the public stream
> - Liking, commenting, and reposting
> - Retrieving user info via `/api/me`
> - Brief walkthrough of the architecture and Auth0 security configuration
>
> **[Watch the demo](YOUR_VIDEO_URL_HERE)**

