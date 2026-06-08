# Changelog

All notable changes to this project are documented in this file.

## 2026-06-08

### Added

- Open-source collaboration files: CONTRIBUTING, CODE_OF_CONDUCT, SECURITY
- GitHub Actions CI workflow for build, tests, style check, and coverage artifact upload
- Dependabot configuration for Gradle dependency updates
- Additional unit tests for poker hand edge cases and PokerStats validation

### Changed

- Refactored Deck implementation for clearer behavior and better API visibility
- Reworked PokerHand evaluation logic for robust hand classification
- Improved PokerStats argument handling and validation
- Upgraded Gradle build script with Java 17 toolchain and JaCoCo reporting
- Rewrote README for portfolio-oriented project presentation
- Flattened source layout to src/main/java and src/test/java only
- Removed all legacy academic/package naming from code and build config
- Enhanced README messaging for DA/AI job portfolio positioning
