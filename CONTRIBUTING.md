# Contributing

Contributions, bug reports, and feature suggestions are welcome!

## Getting Started

1. Fork the repository and create a branch from `master`.
2. Make sure you have JDK 21 and Maven 3.9+ installed.
3. Run the test suite before submitting changes:

```bash
mvn verify
```

## Guidelines

- Keep changes focused and add or update JUnit 5 tests for behavior changes.
- Preserve exact `BigDecimal` arithmetic (2-decimal `HALF_UP` rounding) for financial calculations.
- Open a pull request with a clear summary of what changed and why.
