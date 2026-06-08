# Changelog

All notable changes to this project are documented in this file.

## 2026-06-08

### Added

- Open-source collaboration files: CONTRIBUTING, CODE_OF_CONDUCT, SECURITY
- GitHub Actions CI workflow for build, tests, style check, and coverage artifact upload
- Dependabot configuration for Gradle dependency updates
- Additional unit tests for poker hand edge cases and PokerStats validation
- Interactive challenge mode via PokerChallenge
- New ranking tests for royal flush/straight flush and draw-phase replacement
- Portfolio notes for DA/AI-oriented interview positioning
- HTML report generator from simulation CSV output
- Public project explanation document for open-source readers
- Theoretical probability baseline utility for all hand ranks
- Repeated-run experiment runner for stability summary generation
- Release workflow for publishing analytics artifacts on version tags
- GitHub issue templates and pull request template for public collaboration
- Release checklist for version tagging and artifact verification

### Changed

- Refactored Deck implementation for clearer behavior and better API visibility
- Reworked PokerHand evaluation logic for robust hand classification
- Improved PokerStats argument handling and validation
- Upgraded Gradle build script with Java 17 toolchain and JaCoCo reporting
- Rewrote README for portfolio-oriented project presentation
- Flattened source layout to src/main/java and src/test/java only
- Removed all legacy academic/package naming from code and build config
- Enhanced README messaging for DA/AI job portfolio positioning
- Extended hand ranking API with straight flush and royal flush support
- Refactored PokerStats to output all hand-rank probabilities and optional CSV summary
- Extended PokerStats output to include empirical vs theoretical error comparison
- Updated build and code for Java 8+ runtime compatibility
- Updated CI to validate across JDK 8, 11, and 17
- Added one-click simulation-and-report Gradle task
- Upgraded HTML report with curve comparison and error heat styling
- Added automatic report insights section for top-error rank interpretation
- Added parameterized Gradle task inputs for configurable simulations/experiments
- Added README badges for CI/release/license/runtime visibility
- Added report-level suggested next-run commands based on mean absolute error
- Improved README and project explanation with roadmap and release-readiness guidance
