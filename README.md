<img src="docs/images/intelliheart-logo.svg" alt="IntelliHeart logo" height="72">

# IntelliHeart

A patient-side mobile health service: native Android app in Kotlin (Jetpack Compose), a Spring Boot backend and a FastAPI ML service for a voice assistant in Kazakh and Russian.

![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF)
![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-3DDC84)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F)
![FastAPI](https://img.shields.io/badge/FastAPI-Python%203.11-009688)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-336791)
[![CI](https://github.com/klnumo/intelliheart/actions/workflows/ci.yml/badge.svg)](https://github.com/klnumo/intelliheart/actions/workflows/ci.yml)

University project (6th semester, KazNU). MVP level: good for a demo, not for production use with real medical data.

This is a student project inspired by DAMUMED; it is not affiliated with or endorsed by DAMUMED or its owners.

![Architecture](docs/images/intelliheart-architecture.png)

## Tech stack

| Component | Technologies |
| --- | --- |
| Android app (`frontend/`) | Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel + Coroutines, Retrofit + OkHttp + Gson, DataStore, Android SpeechRecognizer and TextToSpeech |
| Backend (`backend/`) | Kotlin, Spring Boot 3.2, Spring Web, Spring Data JPA / Hibernate, Bean Validation, springdoc-openapi (Swagger UI), BCrypt, WebClient |
| ML service (`ml_service/`) | Python 3.11, FastAPI, scikit-learn intent classifier (joblib), optional OpenAI-compatible LLM layer |
| Database | PostgreSQL 16 (H2 in tests) |
| Infrastructure | Docker, Docker Compose, GitHub Actions |

## Features

- **Accounts.** Registration and login by email and password (BCrypt hashes, server-side sessions). Optional login through a Telegram bot.
- **Family profiles.** A main patient profile can have linked family members.
- **Doctors and appointments.** Search doctors by name or specialization, view free slots, book, reschedule and cancel an appointment.
- **Medical record** of the patient.
- **Analyses.** Upload and download PDF files of test results, generate a PDF report on the device and share it through a FileProvider.
- **Reminders** with Material 3 date and time pickers and local notifications.
- **Notifications** list.
- **Home doctor request.** Send and cancel a request for a doctor visit at home.
- **Support chat** with an AI bot (history is stored on the backend).
- **Voice assistant.** Speech is recognised on the device, sent to `/api/assistant/query`, the backend asks the ML service for an answer and a navigation action (`NAVIGATE_TO_APPOINTMENT`, `NAVIGATE_TO_RECORDS`, `CALL_DOCTOR`, `NAVIGATE_TO_PROFILE`, `NONE`), the app reads the answer aloud and opens the right screen.
- **ML service.** `/predict`, `/batch_predict`, `/health`. If an LLM is configured it answers in the language of the request and returns strict JSON. Otherwise, or on errors, a local intent classifier (`intent_model.pkl`, `vectorizer.pkl`) with prepared answers in Kazakh is used. Without `LLM_API_KEY` the service tries an unofficial DuckDuckGo chat client first, so set your own key for stable results.
- **Settings.** Language (Kazakh / Russian) and dark theme, stored with DataStore.
- **API docs.** Swagger UI at `http://localhost:8080/swagger-ui/index.html`.

Not implemented: doctor's workspace, iOS client, full role model, TLS, audit and integrations with real medical systems.

## Screenshots

![Screens](docs/images/intelliheart-screens.png)

<details>
<summary>Design diagrams</summary>

| | |
| --- | --- |
| ![Navigation](docs/images/navigation_structure.png) | ![ViewModels](docs/images/viewmodel_architecture.png) |
| ![Voice assistant](docs/images/voice_assistant_cycle.png) | ![Security layers](docs/images/security_layers.png) |
| ![Exceptions](docs/images/exception_hierarchy.png) | ![Unit tests (drawn illustration, not a real IDE screenshot)](docs/images/unit_tests_screenshot.png) |

</details>

## Project structure

```text
intelliheart/
├── frontend/        # Android app (Gradle, Kotlin DSL)
│   └── src/main/kotlin/com/intelliheart/
│       ├── network/       # Retrofit client and DTOs
│       ├── ui/            # Compose screens, navigation, theme
│       ├── viewmodel/     # ViewModels for each feature
│       ├── voice/         # SpeechRecognizer and TextToSpeech wrappers
│       └── util/          # PDF generator
├── backend/         # Spring Boot API (Gradle)
│   └── src/main/kotlin/com/intelliheart/
│       ├── controller/ service/ repository/ entity/ dto/
│       ├── ai/            # assistant endpoint, call to the ML service
│       └── config/        # WebClient config, sample data seeder
├── ml_service/      # FastAPI service + intent model
├── docs/images/
└── docker-compose.yml
```

## Running locally

### Backend, ML service and PostgreSQL

```bash
cp .env.example .env   # set POSTGRES_PASSWORD, optional LLM and Telegram values
docker compose up --build
```

Backend: http://localhost:8080, ML service: http://localhost:8000.

Without Docker:

```bash
# ML service
cd ml_service
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --port 8000

# Backend (needs a running PostgreSQL)
cd backend
export POSTGRES_URL=jdbc:postgresql://localhost:5432/intelliheart POSTGRES_USER=postgres POSTGRES_PASSWORD=changeme
./gradlew bootRun
```

### Android app

Open `frontend/` in Android Studio (JDK 17) and run it on an emulator, or build from the command line:

```bash
cd frontend
./gradlew assembleDebug
```

The backend URL is set in `frontend/src/main/kotlin/com/intelliheart/network/RetrofitClient.kt`. The emulator uses `http://10.0.2.2:8080/`. For a physical device use the IP of your machine or `adb reverse tcp:8080 tcp:8080`.

### Environment variables

| Variable | Used by | Purpose |
| --- | --- | --- |
| `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | backend | Database connection |
| `ML_SERVICE_URL` | backend | ML service address (default `http://localhost:8000`) |
| `TELEGRAM_BOT_TOKEN`, `TELEGRAM_BOT_USERNAME` | backend | Telegram login (optional) |
| `LLM_ENABLED`, `LLM_API_URL`, `LLM_API_KEY`, `LLM_MODEL` | ml_service | OpenAI-compatible LLM layer (optional) |

## Tests

```bash
cd backend
./gradlew test
```

Backend unit and web-layer tests (JUnit 5, Mockito, H2): `DoctorServiceTest`, `DoctorControllerTest`, `AiAssistantServiceTest`, `AiAssistantControllerTest`. There are no automated tests for the Android app yet.

CI ([`ci.yml`](.github/workflows/ci.yml)) runs the backend tests, builds the debug APK, checks the ML service and validates and builds the Docker Compose stack.

## My role

University course project (2026). I developed all parts of it myself: the Android app (Kotlin, Jetpack Compose), the Spring Boot backend, the FastAPI ML service with the intent classifier, and the Docker Compose setup.

## Кратко на русском

IntelliHeart — учебный проект (всё разработал сам): мобильный медицинский сервис для пациента (вдохновлён DAMUMED, не связан с ним).
Android-клиент на Kotlin и Jetpack Compose, backend на Kotlin + Spring Boot 3 и PostgreSQL, ML-сервис на FastAPI.
Запись к врачу, медкарта, анализы с PDF, напоминания, вызов врача на дом, чат поддержки и голосовой помощник на казахском и русском.
Запуск backend-части: `cp .env.example .env && docker compose up --build`, приложение открывается в Android Studio.
