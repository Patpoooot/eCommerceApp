# eCommerceApp: Refactoring Project

Semester refactoring project for Software Engineering Course, supervised by Prof. Fahd Kalloubi

## Credits
Forked from [Kousay-Jebir/eCommerceApp](https://github.com/Kousay-Jebir/eCommerceApp)
All original code is by Kousay Jebir; see `originale/README.md`

## Goal
Improve the design and quality of the console e-commerce app by applying
software engineering best practices, such as the SOLID principles, design
patterns and clean code, while preserving its behavior.

## Structure
- `originale/`: the original code with its behavior unchanged, moved into a Maven layout with a baseline test suite
- `refactored/`: the refactored version (Maven project; code in `src/main/java`, tests in `src/test/java`)
- `docs/`: the refactoring log, with the complexity metrics, and the UML class diagrams

## How to run
**Requirements:**
- JDK 17 or newer for both versions
- Maven 3.9+

Check yours first:
```bash
java --version
javac --version
mvn -v
```
Java and javac should report 17 or newer, and Maven should report 3.9 or newer

**Refactored version**
```bash
cd refactored
mvn compile
java -cp target/classes App
```

**Run tests**
```bash
cd refactored
mvn test
```
The original suite runs the same way from `originale`; 27 of its 72 tests fail on purpose: they record defects in the original code.

**Original version**
```bash
cd originale
mvn compile
java -cp target/classes App
```

## Approach
1. Characterization tests on the original behavior
2. Baseline metrics and a list of code smells
3. One commit per refactoring step, with its tests
4. Re-measure and compare

## Refactoring log
See [docs/refactoring-log.md](docs/refactoring-log.md)

## UML diagrams
- [docs/class_diagramme.png](docs/class_diagramme.png): the domain model, with the discount Strategy, the immutable order lines and the product categories
- [docs/checkout_diagramme.png](docs/checkout_diagramme.png): the console flow from `App` to checkout, with the two interfaces the menus depend on, `PaymentGateway` and `PasswordInput`
