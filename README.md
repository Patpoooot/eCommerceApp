# eCommerceApp — Refactoring Project

A Java console shop where customers browse products, manage a cart, apply discounts, place orders, and leave ratings. Administrators manage products and users.

The application was refactored using SOLID principles, design patterns, and automated testing to improve code organization, fix defects, and simplify the shopping experience.

## Authors and credits

- **Authors** — Adam Ajerouassi and Youness El Hachimi
- **Supervisor** — Prof. Fahd Kalloubi
- **Original application** — Kousay Jebir. Forked from [Kousay-Jebir/eCommerceApp](https://github.com/Kousay-Jebir/eCommerceApp). See the [original author's documentation](originale/README.md).

## Contents

- [Repository structure](#repository-structure)
- [Requirements](#requirements)
- [Build and run](#build-and-run)
- [Run the tests](#run-the-tests)
- [Download and run a release](#download-and-run-a-release)
- [Refactoring approach and improvements](#refactoring-approach-and-improvements)
- [GitHub Actions](#github-actions)
- [Documentation](#documentation)

## Repository structure

| Location | Purpose |
| --- | --- |
| [originale/](originale/) | Original application in a Maven layout, with tests that expose its defects. |
| [refactored/](refactored/) | Revised application and regression tests. |
| [docs/](docs/) | Refactoring log, complexity measurements, and UML class diagrams. |
| [.github/workflows/](.github/workflows/) | Automated build, test, and release workflows. |

Each application has its own `pom.xml`, production code in `src/main/java`, and tests in `src/test/java`.

## Requirements

- JDK 17 or newer
- Maven 3.9 or newer
- Git to clone the repository

Check the installed tools in a terminal.

```bash
java --version
javac --version
mvn -v
git --version
```

The Java version shown by Maven must also be 17 or newer. The first Maven build needs internet access to download dependencies.

## Build and run

### 1. Get the project

```bash
git clone https://github.com/Patpoooot/eCommerceApp.git
cd eCommerceApp
```

Run the following source-build commands from this repository directory.

### 2. Build and verify the refactored application

```bash
mvn -B -f refactored/pom.xml clean verify
```

This compiles the code, runs the tests, and creates `refactored/target/ecommerce-refactored-1.0-SNAPSHOT.jar`. A successful run ends with `BUILD SUCCESS`.

### 3. Start the application

```bash
java -cp refactored/target/classes App
```

At the first screen, choose `1` to create an account, then select an admin or customer account. The application starts with sample computers and cameras and an empty user list.

Data is stored in memory. Accounts, catalogue edits, carts, and orders last for the current application session. Restarting the application loads the initial sample catalogue again.

Payment is simulated. Use fictional card details for demonstrations. A valid payment can be approved or declined by the simulated credit check.

### Run the original version for comparison

```bash
mvn -B -f originale/pom.xml compile
java -cp originale/target/classes App
```

## Run the tests

### Refactored application

```bash
mvn -B -f refactored/pom.xml test
```

### Original baseline

```bash
mvn -B -f originale/pom.xml test
```

| Suite | Tests | Passed | Failed | Errors |
| --- | ---: | ---: | ---: | ---: |
| Original baseline | 72 | 45 | 27 | 0 |
| Refactored at commit `9f0b269` | 175 | 175 | 0 | 0 |

The 27 original failures reproduce known defects, including incorrect cart totals and inventory changes after failed checkout. Running that baseline suite is expected to end with `BUILD FAILURE`. The refactoring log records passing equivalents in the revised application.

JUnit reports are written to `originale/target/surefire-reports/` and `refactored/target/surefire-reports/`.

## Download and run a release

1. Open the [v1.0.0 release](https://github.com/Patpoooot/eCommerceApp/releases/tag/v1.0.0).
2. Under **Assets**, download `ecommerce-refactored-1.0-SNAPSHOT.jar`.
3. Open a terminal in the download directory and run the following command with Java 17 or newer.

```bash
java -cp ecommerce-refactored-1.0-SNAPSHOT.jar App
```

The release label is `v1.0.0`. The JAR filename uses the version configured in Maven.

## Refactoring approach and improvements

We first organized the original code as a Maven project and added tests to identify defects. We then recorded code smells, extracted responsibilities, and verified each group of changes.

| Improvement | Application |
| --- | --- |
| **SRP** | Focused menus handle console input and navigation. Domain classes enforce application rules. |
| **OCP** | A shared category registry supplies creation and filtering options. |
| **Strategy** | The cart applies a discount strategy to its current subtotal. |
| **Facade and DIP** | `CheckoutService` coordinates a purchase and receives a `PaymentGateway` that tests can replace. |
| **Information hiding** | Immutable order lines preserve purchase details, and public cart quantity updates go through cart operations. |
| **DRY, KISS, and POLA** | Shared stock checks, simpler navigation, and predictable display methods reduce duplication and unexpected behavior. |
| **Correctness** | Validation covers quantities, product data, and payment fields. Failed checkout preserves purchase state. |

## GitHub Actions

| Workflow | Trigger | Result |
| --- | --- | --- |
| [Java CI](.github/workflows/ci.yml) | Pushes and pull requests | Builds and tests `refactored` on Java 17 and uploads the JAR as a workflow artifact. |
| [Publish release](.github/workflows/release.yml) | Pushed tags matching `v*` | Builds and tests the tagged revision, then publishes its JAR to GitHub Releases after successful verification. |

Workflow progress and results are available under [GitHub Actions](https://github.com/Patpoooot/eCommerceApp/actions). Published versions are available under [Releases](https://github.com/Patpoooot/eCommerceApp/releases).

## Documentation

- [Refactoring log](docs/refactoring-log.md) — problems identified, changes made, verification, and complexity measurements.
- [Domain class diagram](docs/class_diagramme.png) — domain relationships, discount Strategy, and immutable order lines.
- [Checkout class diagram](docs/checkout_diagramme.png) — menu and checkout dependencies.
- [Original documentation](originale/README.md) — the original author's application description.
