# DevMind - AI-Powered Software Engineering Platform

DevMind is a full-stack platform that helps developers generate, review, optimize, test, and track code quality over time.

This repository follows a phase-based build plan so beginners can implement and understand each part step-by-step.

## Phase 1 Status

Phase 1 is complete in this repository:

- Project structure initialized
- Backend dependencies configured (Spring Boot + MySQL)
- Frontend dependencies configured (React + Vite)
- Local MySQL container setup added
- Environment and run instructions documented

## Phase 2 Status

Phase 2 is complete in this repository:

- Controllers implemented for all core modules
- Service interfaces + implementations added
- Request/response DTOs added with validation
- Global exception handling added
- Tracker module connected to MySQL through Spring Data JPA

## Phase 3 Status

Phase 3 is complete in this repository:

- OpenAI/HuggingFace-compatible AI integration added
- Prompt handling implemented for generation/analysis modules
- AI status endpoint added
- Services now use AI first and fall back to local heuristics when AI is not configured

## Phase 4 Status

Phase 4 is complete in this repository:

- Modular React UI with route-based pages for every DevMind module
- API integration for generation, analysis, quality, and tracker workflows
- Loading, error, and result-state handling on each screen
- Dashboard with AI status visibility and module navigation
- Responsive layout for desktop and mobile

### Phase 2 API Endpoints

#### Code Generation

- `POST /api/v1/code-generation/generate`

#### Bug Detection

- `POST /api/v1/bug-detection/analyze`

#### Code Optimization

- `POST /api/v1/code-optimization/optimize`

#### Test Case Generator

- `POST /api/v1/test-cases/generate`

#### Code Quality Analyzer

- `POST /api/v1/code-quality/analyze`

#### Developer Performance Tracker

- `POST /api/v1/tracker/users`
- `POST /api/v1/tracker/activities`
- `POST /api/v1/tracker/scores`
- `GET /api/v1/tracker/users/{userId}/summary`
- `GET /api/v1/tracker/users/{userId}/activities?limit=20`

#### AI Integration

- `GET /api/v1/ai/status`

## Tech Stack

- Backend: Java 17+, Spring Boot, REST APIs
- Frontend: React + Vite
- Database: MySQL 8
- AI Provider: OpenAI or HuggingFace-compatible API

## Folder Structure

```text
devmind/
|- backend/
|  |- pom.xml
|  |- src/main/java/com/devmind/
|  |  |- DevmindApplication.java
|  |  |- common/
|  |  |- codegen/
|  |  |- bugdetection/
|  |  |- optimization/
|  |  |- testcase/
|  |  |- quality/
|  |  |- tracker/
|  |- src/main/resources/application.yml
|  |- src/test/java/com/devmind/DevmindApplicationTests.java
|- frontend/
|  |- package.json
|  |- vite.config.js
|  |- index.html
|  |- src/main.jsx
|  |- src/App.jsx
|  |- src/App.css
|- docker-compose.yml
|- .gitignore
```

## Prerequisites

Install the following tools:

1. JDK 17 or newer
2. Maven 3.9+
3. Node.js 20+
4. Docker Desktop (for local MySQL)

## Quick Start (Phase 1)

### 1) Start MySQL

```bash
docker compose up -d
```

### 2) Run Backend

```bash
cd backend
mvn spring-boot:run
```

Optional AI environment variables (PowerShell):

```powershell
$env:AI_PROVIDER="openai"
$env:AI_API_KEY="your_api_key_here"
$env:AI_BASE_URL="https://api.openai.com/v1"
$env:AI_MODEL="gpt-4o-mini"
$env:AI_TEMPERATURE="0.2"
$env:AI_MAX_TOKENS="1400"
```

For HuggingFace provider, you can set:

```powershell
$env:AI_PROVIDER="huggingface"
$env:AI_API_KEY="your_hf_token"
$env:AI_BASE_URL="https://api-inference.huggingface.co"
$env:AI_MODEL="meta-llama/Meta-Llama-3-8B-Instruct"
```

Health endpoint:

```text
http://localhost:8080/actuator/health
```

### 3) Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend URL:

```text
http://localhost:5173
```

### 4) Frontend Routes (Phase 4)

- `/dashboard`
- `/code-generation`
- `/bug-detection`
- `/optimization`
- `/test-cases`
- `/quality`
- `/tracker`

## What Happens Next

Phase 5 will implement:

- Explicit SQL schema scripts for Users, CodeHistory, and Scores tables
- Migration strategy and seed data
- Repository query refinements and indexing guidance

## Phase 3 Quick API Demo

Check AI status:

```bash
curl http://localhost:8080/api/v1/ai/status
```

Generate code:

```bash
curl -X POST http://localhost:8080/api/v1/code-generation/generate \
	-H "Content-Type: application/json" \
	-d '{"problemDescription":"Create a stack using array","language":"java","style":"beginner-friendly"}'
```

Analyze bugs:

```bash
curl -X POST http://localhost:8080/api/v1/bug-detection/analyze \
	-H "Content-Type: application/json" \
	-d '{"language":"java","code":"public class A { public static void main(String[] args) { while(true){} }"}'
```
