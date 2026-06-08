# Portfolio Notes (DA/AI Positioning)

## What This Project Demonstrates

- Strong Java fundamentals: class design, encapsulation, exception handling, and testability
- Statistical thinking: Monte Carlo simulation and empirical probability estimation
- Engineering discipline: CI automation, style checks, and reproducible builds
- Edge-case rigor: explicit handling for straights with low/high ace and duplicate-card protection
- Product execution: adding an interactive mode without breaking core model boundaries
- Data interoperability: CSV-ready simulation outputs for analytics workflows
- Quantitative validation: empirical metrics compared against theoretical probabilities
- Communication clarity: auto-generated HTML report for visual delivery

## Suggested Interview Talking Points

1. Why model the game with domain objects (`Card`, `Deck`, `PokerHand`)
2. How hand classification logic avoids false positives between similar patterns
3. Why automated tests and CI matter even for small projects
4. How this foundation can scale to data pipeline or model-serving code quality expectations

## Next Evolution Toward AI/DA Portfolio

- Load exported CSV in notebooks to visualize rank distributions and trend stability
- Add confidence intervals for estimated hand probabilities
- Compare empirical outcomes to theoretical probabilities and explain variance
