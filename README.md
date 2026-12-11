# ParaBank Test Automation Framework

An automated UI and REST API QA suite for [ParaBank](https://parabank.parasoft.com/parabank), built with **Java 17**, **Selenium 4**, **TestNG**, and **RestAssured**.

## Tech Stack

| Component | Technology / Version |
| :--- | :--- |
| Language | Java 17 |
| Build Tool | Apache Maven (Compiler Plugin `3.13.0`, Surefire Plugin `3.5.0`) |
| UI Automation | Selenium Java `4.25.0` (uses built-in Selenium Manager) |
| Test Framework | TestNG `7.10.2` |
| API Testing | RestAssured `5.5.0` |
| Reporting | ExtentReports `5.1.2` |
| Logging | Apache Log4j2 `2.24.1` |
| CI/CD | GitHub Actions |

## Key Features

- **Page Object Model (POM):** Modular page classes (`LoginPage`, `RegisterPage`, `AccountsOverviewPage`, `OpenNewAccountPage`, `TransferFundsPage`, `BillPayPage`, `RequestLoanPage`) extending `BasePage`.
- **Parallel Execution:** Thread-safe `ThreadLocal<WebDriver>` management in `DriverFactory` with TestNG `parallel="classes"` and `thread-count="3"` configured in `src/test/resources/testng.xml`.
- **Cross-Browser & Headless Support:** Supports `chrome`, `firefox`, and `edge`, configurable via `config.properties` or Maven `-D` flags.
- **Test Isolation:** UI tests register unique timestamp-based customers via `BaseTest.autoRegisterFreshCustomer()` and `DataGenerator` to avoid shared-state interference on the public demo site.
- **Retry Mechanism:** Failed tests are automatically retried once (`MAX_RETRY_COUNT = 1`) via `RetryAnalyzer` and `RetryAnnotationTransformer`.
- **Reporting, Screenshots & Logs:**
  - HTML Report: `target/reports/ExtentReport.html`
  - Failure Screenshots: `target/screenshots/`
  - Rolling Logs: `target/logs/parabank-automation.log`
- **Test Case Documentation:** Includes `ParaBank_Test_Cases.xlsx` in the repository root.

## Project Structure

```text
.
├── .github/workflows/
│   └── ci.yml                          # GitHub Actions workflow (headless execution & artifact upload)
├── src/
│   ├── main/java/
│   │   ├── pages/                      # Page Object classes
│   │   │   ├── AccountsOverviewPage.java
│   │   │   ├── BasePage.java
│   │   │   ├── BillPayPage.java
│   │   │   ├── LoginPage.java
│   │   │   ├── OpenNewAccountPage.java
│   │   │   ├── RegisterPage.java
│   │   │   ├── RequestLoanPage.java
│   │   │   └── TransferFundsPage.java
│   │   └── utils/                      # Framework utilities
│   │       ├── ConfigReader.java
│   │       ├── DataGenerator.java
│   │       ├── DriverFactory.java
│   │       ├── ExtentReportManager.java
│   │       ├── ScreenshotUtil.java
│   │       └── WaitUtils.java
│   └── test/
│       ├── java/
│       │   ├── base/BaseTest.java      # WebDriver lifecycle & customer auto-registration
│       │   ├── listeners/              # TestNG reporting & retry listeners
│       │   │   ├── RetryAnalyzer.java
│       │   │   ├── RetryAnnotationTransformer.java
│       │   │   └── TestListener.java
│       │   └── tests/                  # UI & API test classes
│       │       ├── BillPayTest.java
│       │       ├── LoginTest.java
│       │       ├── LogoutTest.java
│       │       ├── OpenNewAccountTest.java
│       │       ├── ParaBankApiTest.java
│       │       ├── RegisterTest.java
│       │       ├── RequestLoanTest.java
│       │       └── TransferFundsTest.java
│       └── resources/
│           ├── config.properties       # Environment, browser, timeout, and test data config
│           ├── log4j2.xml              # Console & rolling file logger configuration
│           └── testng.xml              # Default TestNG suite configuration
├── ParaBank_Test_Cases.xlsx            # Test case documentation
└── pom.xml                             # Maven dependencies and Surefire configuration
```

## Test Coverage

| Test Class | Scope | TestNG Groups |
| :--- | :--- | :--- |
| `RegisterTest` | Unique customer registration | `smoke`, `regression` |
| `LoginTest` | Valid login and data-driven invalid credential checks | `smoke`, `negative`, `regression` |
| `OpenNewAccountTest` | Opening Savings and Checking accounts | `smoke`, `regression` |
| `TransferFundsTest` | Inter-account fund transfers and balance verification | `smoke`, `regression` |
| `BillPayTest` | Valid bill payment, empty form validation, mismatched accounts, invalid amounts | `smoke`, `negative`, `regression` |
| `RequestLoanTest` | Approved and denied loan request scenarios | `smoke`, `negative`, `regression` |
| `LogoutTest` | Session termination and blocked access to protected pages | `smoke`, `regression` |
| `ParaBankApiTest` | REST API checks for login, customer accounts, transfers, and transactions | `api`, `negative`, `regression` |

## Prerequisites

- **JDK 17** or higher
- **Apache Maven** 3.8+
- **Chrome**, **Firefox**, or **Edge** installed locally (Selenium Manager resolves the matching driver automatically)

## Running Tests

### Run the full TestNG suite
```bash
mvn clean test
```

### Run in headless mode or specify a browser
```bash
mvn clean test -Dbrowser=chrome -Dheadless=true
mvn clean test -Dbrowser=firefox -Dheadless=true
mvn clean test -Dbrowser=edge -Dheadless=true
```

### Run specific TestNG groups
Available groups: `smoke`, `regression`, `negative`, `api`.
```bash
mvn clean test -Dgroups=smoke
mvn clean test -Dgroups=api -Dheadless=true
```

### Override configuration properties
`ConfigReader` checks JVM system properties (`-D`) before falling back to `src/test/resources/config.properties`:
```bash
mvn clean test -Dbase.url=https://parabank.parasoft.com/parabank -Dexplicit.wait.seconds=25
```

## CI/CD (GitHub Actions)

The workflow in `.github/workflows/ci.yml` runs automatically on pushes and pull requests to `main` / `master`, and supports manual triggers (`workflow_dispatch`) with optional `browser` (`chrome`, `firefox`, `edge`) and `groups` inputs.

After execution, the workflow uploads `parabank-test-reports` (retained for 14 days) containing:
- `target/reports/`
- `target/screenshots/`
- `target/logs/`
- `target/surefire-reports/`
