# Release Checklist

## Before Tagging

- [ ] Run local verification commands
- [ ] Confirm CI is green on the main branch
- [ ] Review generated report artifacts
- [ ] Update CHANGELOG.md if needed
- [ ] Check README examples still match actual commands

## Recommended Commands

Windows:

    .\\gradlew.bat clean test
    .\\gradlew.bat simulateAndRenderReport
    .\\gradlew.bat runStabilityExperiment

macOS/Linux:

    ./gradlew clean test
    ./gradlew simulateAndRenderReport
    ./gradlew runStabilityExperiment

## Tagging

Example:

    git tag v0.1.0
    git push origin v0.1.0

Tag pushes matching `v*` trigger the release workflow and upload analytics artifacts automatically.
