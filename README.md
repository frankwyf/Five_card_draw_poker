# Five-Card Draw Poker in Java

[![CI](https://github.com/frankwyf/Five_card_draw_poker/actions/workflows/ci.yml/badge.svg)](https://github.com/frankwyf/Five_card_draw_poker/actions/workflows/ci.yml)
[![Release Artifacts](https://github.com/frankwyf/Five_card_draw_poker/actions/workflows/release-artifacts.yml/badge.svg)](https://github.com/frankwyf/Five_card_draw_poker/actions/workflows/release-artifacts.yml)
[![Java](https://img.shields.io/badge/Java-8%2B-0b7285)](https://adoptium.net/)
[![License: MIT](https://img.shields.io/badge/License-MIT-1f8a3b.svg)](LICENSE)

A clean Java implementation of five-card draw poker mechanics, hand analysis, and Monte Carlo statistics.

![Report Preview](docs/assets/report-preview.svg)

This project is maintained as an open-source portfolio piece focused on:

- Object-oriented design
- Domain modeling clarity
- Automated quality checks
- Reproducible build and test pipelines

## Highlights

- Interactive challenge mode with one-draw decisions across multiple rounds
- Full hand ranking spectrum (High Card to Royal Flush)
- Simulation output exportable to CSV for downstream DA/AI analysis
- Empirical vs theoretical probability comparison with absolute error metrics
- HTML report generation for quick visual storytelling

## DA/AI Career Relevance

This repository is designed as a foundation-skills proof point for DA/AI roles.

- Data reasoning: Monte Carlo simulation and empirical probability estimation
- Engineering quality: test coverage, CI, style checks, and reproducible builds
- Software fundamentals: object-oriented modeling, exception design, and edge-case handling
- Experiment readiness: command-line driven trial scaling for quick statistical experiments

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

- Java 8+ (verified in CI on JDK 8, 11, and 17)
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

To also export summary metrics as CSV:

	.\gradlew.bat run --args="build/log.txt 10000 build/stats.csv"

The CSV can be loaded into Python, R, or BI tools for further analysis.

To generate an HTML report from CSV:

	.\gradlew.bat renderReport

Default report path: build/stats-report.html

Report now includes:

- Distribution bars
- Empirical vs theoretical curve
- Auto insights with top error ranks
- Suggested next experiment parameters

One-click simulation + report pipeline:

	.\gradlew.bat simulateAndRenderReport

Custom one-click run (example with 50,000 trials and custom outputs):

	.\gradlew.bat simulateAndRenderReport -PreportTrials=50000 -PreportLogOut=build/custom-log.txt -PstatsCsvOut=build/custom-stats.csv -PstatsCsvIn=build/custom-stats.csv -PreportHtmlOut=build/custom-report.html

Repeated-run stability experiment (outputs aggregate error statistics):

	.\gradlew.bat runStabilityExperiment

Custom experiment (example with 20 runs, 8,000 trials/run):

	.\gradlew.bat runStabilityExperiment -PexperimentRuns=20 -PexperimentTrials=8000 -PexperimentOut=build/exp-20x8000.csv

Default experiment summary path: build/experiment-summary.csv

### Play Interactive Challenge Mode

Windows:

	.\gradlew.bat playChallenge

macOS/Linux:

	./gradlew playChallenge

### Custom Simulation Run

The main class accepts:

1. Output log filename
2. Optional number of trials

Example:

	.\gradlew.bat run --args="build/log.txt 10000"

## Project Layout

- src/main/java: game model and simulation logic
- src/test/java: unit tests
- config/checkstyle: style rules
- .github/workflows: CI workflows

## Quality Gates

- Unit tests run on every push and pull request
- Checkstyle runs in CI
- JaCoCo coverage report is generated during test phase
- Tagged releases (`v*`) auto-generate and upload analytics artifacts

## Why This Project

This repository demonstrates practical Java skills beyond syntax:

- Designing cohesive classes with explicit responsibilities
- Implementing rule-based evaluation logic cleanly
- Writing deterministic, readable tests
- Shipping a project with open-source hygiene and CI automation

For DA/AI applications, it also shows the ability to connect code correctness with measurable statistical outputs.

The added challenge mode demonstrates product thinking: same domain model, different user-facing experience.

## Contributing

Contributions are welcome. See CONTRIBUTING.md.

For release preparation steps, see RELEASE_CHECKLIST.md.

## Portfolio Notes

For DA/AI-focused interview framing and extension ideas, see PORTFOLIO_NOTES.md.

For a public project explanation (non-personal), see PROJECT_EXPLANATION.md.

## Roadmap

- Add notebook-ready downstream examples using exported CSV artifacts
- Compare empirical probabilities against closed-form theory across multiple run sizes
- Extend the engine to support additional poker variants while preserving the current core model

## Security

If you find a vulnerability, see SECURITY.md.

## License

Released under the MIT License. See LICENSE.

