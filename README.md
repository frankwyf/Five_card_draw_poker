# Five-Card Draw Poker in Java

A clean Java implementation of five-card draw poker mechanics, hand analysis, and Monte Carlo statistics.

This project is maintained as an open-source portfolio piece focused on:

- Object-oriented design
- Domain modeling clarity
- Automated quality checks
- Reproducible build and test pipelines

## How The Game Works

In five-card draw, each player is dealt five cards from a standard 52-card deck.

In this project, we model the core first phase: dealing and evaluating the initial hand.
The evaluator detects these scoring hands:

- Pair
- Two Pairs
- Three of a Kind
- Straight (including A-2-3-4-5 and T-J-Q-K-A)
- Flush
- Full House
- Four of a Kind

`PokerStats` repeatedly deals hands and estimates empirical probabilities for each category.

## Tech Stack

- Java 17 (toolchain)
- Gradle Wrapper
- JUnit 5 + Hamcrest
- Checkstyle
- JaCoCo coverage reports
- GitHub Actions CI

## Quick Start

### Build and Test

Windows:

	.\gradlew.bat clean test

macOS/Linux:

	./gradlew clean test

### Run Simulation

Windows:

	.\gradlew.bat run

macOS/Linux:

	./gradlew run

Default runtime arguments produce a log at build/log.txt.

### Custom Simulation Run

The main class accepts:

1. Output log filename
2. Optional number of trials

Example:

	.\gradlew.bat run --args="build/log.txt 10000"

## Project Layout

- src/main/java/comp1721/cwk2: game model and simulation logic
- src/test/java/comp1721/cwk2: unit tests
- config/checkstyle: style rules
- .github/workflows: CI workflows

## Quality Gates

- Unit tests run on every push and pull request
- Checkstyle runs in CI
- JaCoCo coverage report is generated during test phase

## Why This Project

This repository demonstrates practical Java skills beyond syntax:

- Designing cohesive classes with explicit responsibilities
- Implementing rule-based evaluation logic cleanly
- Writing deterministic, readable tests
- Shipping a project with open-source hygiene and CI automation

## Contributing

Contributions are welcome. See CONTRIBUTING.md.

## Security

If you find a vulnerability, see SECURITY.md.

## License

Released under the MIT License. See LICENSE.

