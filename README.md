# Always Taylorian

[![CI](https://github.com/nnnoiseT-T/always-taylorian/actions/workflows/ci.yml/badge.svg)](https://github.com/nnnoiseT-T/always-taylorian/actions/workflows/ci.yml)


**Always Taylorian — Designed for Taylorians' Lifelong Learning**

Java MVC application for the CSC61204 Software Construction group assignment (Scenario 4: Lifelong Learning App).

## Scenario

A lifelong learning platform for graduated Taylor's University alumni, supporting skill tracking, course registration, personalised learning path recommendations, and milestone notifications.

## Features

- Maven project with Swing MVC and role-based navigation (Alumni, Admin, Lecturer)
- Alumni login and registration
- Admin dashboard for skill-domain, lecturer, and course management
- Lecturer dashboard for course catalog and learning materials
- Alumni dashboard, learning path recommendations, and course registration
- SQLite persistence for users, courses, learning resources, and enrollments
- Strategy pattern for personalised learning path recommendations
- Observer pattern for milestone notifications
- Gemini API integration for AI learning advice (`GEMINI_API_KEY` environment variable)

## Quick Start

Requirements: **Java 17**, **Maven 3.9+**

```bash
mvn verify          # compile, run tests, JaCoCo check (≥75%)
mvn exec:java       # launch Swing GUI
```

Packaged jar:

```bash
mvn package
java -jar target/always-taylorian-1.0.0-SNAPSHOT.jar
```

On first run, SQLite creates `data/always-taylorian.db` automatically with seeded demo accounts.

**Admin account** (for testing the admin dashboard):

| Email | Password |
|-------|----------|
| `admin@alwaystaylorian.edu` | `admin123` |

Optional Gemini advice:

```bash
export GEMINI_API_KEY=your_key_here
mvn exec:java
```

## Testing

- **125** JUnit 5 tests (**124** run, **1** `@Disabled` deliberate-failure demo)
- Includes `@ParameterizedTest`, `assertAll`, and `assertThrows`
- JaCoCo line coverage **≥ 75%** on business logic (`view` / `controller` excluded)
- Report after verify: `target/site/jacoco/index.html`

Key test classes:

| Class | Purpose |
|-------|---------|
| `SystemIntegrationTest` | 5 system-level flows (auth, enrollment, strategy, admin, API fallback) |
| `DeliberatelyFailingDemonstrationTest` | Rubric deliberate failure (`@Disabled` in CI) |
| `AuthServiceTest`, `LearningPathService*Test` | Unit tests for core services |
| `RepositoryIntegrationTest`, `CategoryRepositoryTest` | SQLite persistence |

## Project Layout

```
src/main/java/com/csc61204/ets/
├── Application.java              Entry point
├── controller/                   MVC controller + role navigation handlers
├── model/                        Domain entities and catalogs
├── observer/                     Milestone Observer pattern
├── repository/                   SQLite persistence
├── service/                      Business logic
├── strategy/                     Learning-path Strategy pattern
└── view/                         Swing UI panels

src/test/java/                    JUnit 5 tests (mirror package structure)
.github/workflows/ci.yml          GitHub Actions (mvn verify)
```

## Handoff / Packaging Notes

When sharing the project zip with teammates, **exclude**:

- `target/` — rebuild with `mvn verify`
- `data/*.db` — local SQLite; each machine gets a fresh DB on first run
- `.idea/`, `.vscode/`, `*.iml` — IDE settings

Include: `src/`, `pom.xml`, `README.md`, `.github/` (if using CI).

## Demo Accounts

Each major domain has at least four skill focuses; each focus has one dedicated lecturer account.

| Domain | Skill Focus | Email | Password |
|--------|-------------|-------|----------|
| **Computing** | Software Construction | `reema@alwaystaylorian.edu` | `reema123` |
| | Web Development Technologies | `siti.hajar@alwaystaylorian.edu` | `siti123` |
| | Software Testing | `abdul.hadi@alwaystaylorian.edu` | `hadi123` |
| | Data Analytics | `noraini@alwaystaylorian.edu` | `noraini123` |
| | Cybersecurity | `rajesh@alwaystaylorian.edu` | `rajesh123` |
| **Professional Growth** | Project Management & Leadership | `sarah.lim@alwaystaylorian.edu` | `sarah123` |
| | Professional Communication | `michelle.tan@alwaystaylorian.edu` | `michelle123` |
| | Career Development & Networking | `jason.ong@alwaystaylorian.edu` | `jason123` |
| | Innovation & Entrepreneurship | `priya@alwaystaylorian.edu` | `priya123` |
| **Social Science** | Social Research Methods | `ahmad.faisal@alwaystaylorian.edu` | `faisal123` |
| | Behaviour & Society | `lim.meiling@alwaystaylorian.edu` | `meiling123` |
| | Economics & Public Policy | `helen.chua@alwaystaylorian.edu` | `helen123` |
| | Cultural Studies & Diversity | `amirah@alwaystaylorian.edu` | `amirah123` |
| **Basic Natural Science** | Scientific Literacy | `wong@alwaystaylorian.edu` | `wong123` |
| | Environment & Sustainability | `arif@alwaystaylorian.edu` | `arif123` |
| | Physics in Everyday Life | `kevin.lee@alwaystaylorian.edu` | `kevin123` |
| | Life Sciences for Professionals | `sunita@alwaystaylorian.edu` | `sunita123` |
| **Alumni** | — | `0378970@sd.taylors.edu.my` | `student123` |
| **Admin** | — | `admin@alwaystaylorian.edu` | `admin123` |

## Team

| GitHub | Role |
|--------|------|
| [nnnoiseT-T](https://github.com/nnnoiseT-T) | Member |
| [masai007](https://github.com/masai007) | Member |
| [ez7rx](https://github.com/ez7rx) | Member |

