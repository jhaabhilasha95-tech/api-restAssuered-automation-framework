# Lead Manager — API automation (REST Assured + TestNG)

Integration tests for **POST /api/login**, **GET /api/leads** (pagination), and **POST /api/leads**, including success paths, invalid input, authorization, and error responses.

---

## Tools and frameworks used

| Tool / framework | Purpose | Version |
|------------------|---------|---------|
| Java | Language | 11 (`pom.xml`) |
| Maven | Build and test execution | 3.6+ |
| REST Assured | HTTP API testing | 5.5.5 (BOM) |
| Jackson | JSON request bodies | 2.17.x |
| Hamcrest | Response assertions | 2.2 |
| TestNG | Tests, suite XML, listeners | 7.9.0 |
| commons-logging | Test classpath clarity | 1.3.4 |
| ExtentReports | HTML test report | 5.1.1 |
| SLF4J + slf4j-simple | Logging | 2.0.13 |

---

## Setup instructions

Install and verify:

### 1. JDK 11 or newer

| OS | Example |
|----|---------|
| **macOS** | [Eclipse Temurin 11](https://adoptium.net/), or `brew install openjdk@11` and configure `PATH` |
| **Windows** | [Temurin 11](https://adoptium.net/) or `winget install Microsoft.OpenJDK.11` |
| **Linux** | `sudo apt update && sudo apt install openjdk-11-jdk` |

```bash
java -version
```

### 2. Maven 3.6+

| OS | Example |
|----|---------|
| **macOS** | `brew install maven` |
| **Windows** | [Maven](https://maven.apache.org/download.cgi) on `PATH`, or `choco install maven` |
| **Linux** | `sudo apt install maven` |

```bash
mvn -version
```

### 3. Network and configuration

Tests call the **`base.url`** in **`src/test/resources/config.properties`**. That host must be reachable. Adjust `base.url`, `admin.email`, and `admin.password` if you target another environment.

---

## How to execute automated tests

From **`restassured-java/`** (directory containing `pom.xml`):

```bash
mvn clean test
```

Runs **`src/test/resources/testng.xml`** (`LoginApiTest`, `LeadsApiTest`).

**Explicit Maven settings:**

```bash
mvn -gs maven-settings.xml -s maven-settings.xml clean test
```

**Clean local Maven cache for this run** (e.g. corrupt REST Assured JARs in `~/.m2`):

```bash
mvn -Dmaven.repo.local="$(pwd)/.m2-local" clean test
```

### Configuration

| Property | Meaning |
|----------|---------|
| `base.url` | API origin (trailing slash optional) |
| `admin.email`, `admin.password` | Credentials for `/api/login` |

**Overrides:** Java system properties (`-Dbase.url=...`) or environment variables `BASE_URL`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` (see `ApiConfig`).

### Reports and outputs

| Output | Location |
|--------|----------|
| Extent HTML | `TestReport/api-report.html` |
| Surefire | `target/surefire-reports/` |

`TestReport/` and `.m2-local/` are gitignored.

---

## Covered scenarios

| Area | What is exercised |
|------|-------------------|
| **POST /api/login** | Valid 200; unknown email / wrong password 401; empty body 400; malformed JSON / wrong `Content-Type` 500 |
| **GET /api/leads** | Valid Bearer 200; `page` / `pageSize`; missing or invalid auth 401; message checks where applicable |
| **POST /api/leads** | Valid 201; no auth 401; empty body / validation 400; invalid priority or status 400; malformed JSON 500; duplicate-email behavior |

---

## Framework overview

| Layer | Responsibility |
|-------|----------------|
| **Config** (`ApiConfig`) | URLs as absolute URIs, credentials, login body map |
| **Client** (`AuthClient`) | Bearer token via login |
| **Common** (`AbstractApiTest`) | `RestAssured.reset()` per class |
| **Tests** | `LoginApiTest`, `LeadsApiTest` — fluent REST Assured + Hamcrest |
| **Listener / reporting** | `ApiTestListener` → `ExtentReportManager` |

---

## Project layout

```
restassured-java/
├── pom.xml, maven-settings.xml, .mvn/maven.config
└── src/test/
    ├── java/com/leadmanager/api/
    │   ├── common/, config/, client/, listener/, reporting/, tests/
    └── resources/testng.xml, config.properties
```

---

## Note on stability

Most assertions use **HTTP status** and **`success`**. A few tests match **substrings** in error text (`Bearer`, `expired`); update those if the API changes messages without changing behavior.
