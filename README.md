# Simplified Yahtzee — Software Quality and Testing

This project contains a Java implementation of **Simplified Yahtzee** and the quality-assurance work created for the course **Software Quality and Testing, 811306A-3017**.

The software is a command-line dice game. The project starts with a testing plan, continues with test implementations and quality controls, and finishes with a concise report describing the results and changes made during implementation.

## The application

Simplified Yahtzee supports 1–4 players and a 13-round game. Each player takes turns rolling five dice, may reroll selected dice up to twice, and assigns the result to a scoring category. A category can be used only once, even when it scores zero.

The implementation includes:

- `Die`, `Player`, and `PlayerInput` for dice values and player input handling.
- `ScoreSheet` for all 13 scoring categories, including upper-section sums, three/four of a kind, full house, straights, Yahtzee, and chance.
- `Game` for turn order, rerolls, category use, and game state.
- `Main` for the command-line interface and complete game flow.

The [testing plan](<reports/Test Plan, SW Q&A 2026.pdf>) was created before the implementation work. It defines white-box and black-box testing goals, boundaries and equivalence classes, performance expectations, and maintainability measures. The plan was adapted during the implementation. [The final report](reports/report.pdf) briefly summarizes the completed work and the deviations from the original plan. The GitHub actions pipeline reports the automated test results.

## What was tested

JUnit tests in [`src/test/java/com/sqt/`](src/test/java/com/sqt/) exercise the application at unit and game-flow levels:

- Valid and invalid player counts, menu choices, scoring-category selections, and reroll selections.
- Dice values, initial rolls, reroll limits, and reroll behavior.
- Turn order and complete games with 1–4 players.
- Category uniqueness and all 13 scoring categories.
- Boundary, valid, and invalid dice combinations.
- Enumeration of either all 7,776 possible five-dice combinations, or a representative set for each scoring category.
- Full-game CLI scenarios and performance checks for the scoring calculations.

To keep testing practical, loop coverage was reduced to valid and invalid boundaries instead of every possible execution. All dice combinations were retained for the Chance calculation and the performance test.

## Quality tools

The Maven build integrates three quality tools in [`pom.xml`](pom.xml):

- **JaCoCo** for line and branch coverage. JaCoCo instruction coverage is **100%** and branch coverage is **99%**; the only missed branch is an unreachable `enum` default case in the `ScoreSheet` scoring switch.
- **PIT** for mutation testing. Mutation testing uses selected boundary, increment, negation, math, and return mutators, and reached **100% mutation coverage** under the project configuration.
- **SpotBugs** for static analysis and defect detection.

JaCoCo line and branch coverage both have a **90% threshold**, and PIT mutation coverage has an **80% threshold**. A build fails if a threshold is not met. The original plan also discussed separate condition and method coverage, but the implemented build verifies instruction/line and branch coverage; 100% method coverage is demonstrated indirectly rather than configured as a separate threshold.

## Automated quality checks

[The GitHub Actions workflow](.github/workflows/java-quality-checks.yml) runs `mvn --batch-mode verify` on every push or pull request to `main`, as well as manually. It checks the project with JDK 21, 25, and 27, running the complete test suite and quality checks on each version.

## Defects found

The project identified five defects: two off-by-one errors, one condition error, one index error, and one encapsulation issue. Three occurred in `ScoreSheet` and two in `Game`. Four were found by JUnit test cases and one with SpotBugs. Details are documented in [the bug report](<reports/bug_report.pdf>).

## Project artifacts

- [Testing plan](<reports/Test Plan, SW Q&A 2026.pdf>) — original testing goals and planned techniques.
- [Bug report](<reports/bug_report.pdf>) — reproduced defects and affected components.
- [Final report](reports/report.pdf) — achieved coverage, tools, bugs found, and changes to the plan.
- [Maven configuration](pom.xml) — dependencies, coverage rules, mutation settings, and static analysis.
- [Continuous integration workflow](.github/workflows/java-quality-checks.yml) — multi-JDK automated verification.

## Running the project

### Prerequisites

- JDK 21 or newer
- Maven 3+

Check the installed tools:

```bash
java --version
mvn --version
```

### Build and test

Run all tests:

```bash
mvn test
```

Run tests and all configured quality checks:

```bash
mvn verify
```

Run a specific test class or method:

```bash
mvn -Dtest=TestScoreSheet test
mvn -Dtest=TestScoreSheet#testScoreChance test
```

### Play the game

Compile and start the command-line application:

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.sqt.Main"
```

Follow the prompts to select the number of players, roll and reroll dice, and choose one of the 13 scoring categories each round.
