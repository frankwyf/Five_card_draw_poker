# Project Explanation

## Why This Repository Exists

This repository is a compact proof of core software engineering capability for DA/AI pathways.
It intentionally combines domain modeling, statistical simulation, and deliverable reporting in one project.

## What It Solves

- Models five-card draw poker entities and hand evaluation
- Runs Monte Carlo simulations for empirical hand probabilities
- Compares empirical outcomes against theoretical combinatorics baselines
- Exports machine-readable CSV and human-readable HTML report artifacts
- Runs repeated experiments to quantify estimation stability

## Engineering Decisions

- Domain-first object design (`Card`, `Deck`, `PokerHand`)
- Single-source hand ranking logic reused by simulation and interactive mode
- Input validation and exception handling for edge cases
- CI and testing for reproducibility and maintainability
- Java 8+ compatibility to lower runtime friction across environments
- Parameterized task entrypoints to support repeatable experiment tuning
- Collaboration assets for public maintenance, including issue and PR templates

## Report Interpretation

The report includes:

- Distribution bars: empirical probability by hand rank
- Curve chart: empirical vs theoretical trend across ranks
- Heat-tinted comparison table: larger absolute error is highlighted more strongly
- Auto insights: top error ranks and mean absolute error summary

Absolute error is computed as:

$$
\left| p_{empirical} - p_{theory} \right|
$$

## How To Reproduce End-to-End

1. Run simulation and generate report in one command:

   - Windows: `.\\gradlew.bat simulateAndRenderReport`
   - macOS/Linux: `./gradlew simulateAndRenderReport`

2. Open generated artifacts:

   - CSV: `build/stats.csv`
   - HTML report: `build/stats-report.html`

3. For stability analysis across multiple runs:

   - Windows: `.\\gradlew.bat runStabilityExperiment`
   - macOS/Linux: `./gradlew runStabilityExperiment`

   Output: `build/experiment-summary.csv`

4. For configurable runs, task inputs can be overridden with Gradle properties.

   Example:

   - `-PreportTrials=50000`
   - `-PexperimentRuns=20`

5. On tag pushes matching `v*`, GitHub Actions automatically publishes report artifacts in a release.

## Repository Readiness

The repository now includes:

- CI validation across multiple JDK versions
- Release automation for analytics artifacts
- Issue and pull request templates for public collaboration
- A release checklist for repeatable tagging and artifact review

## Suggested Future Extensions

- Confidence intervals for empirical estimates
- Multi-run trend tracking and variance diagnostics
- Export API for notebook-first analysis workflows
- Additional game variants using the same model primitives
