# AnnuityPlanGenerator

[![CI](https://github.com/Mostafasaead/AnnuityPlanGenerator/actions/workflows/ci.yml/badge.svg)](https://github.com/Mostafasaead/AnnuityPlanGenerator/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A lightweight Spring Boot REST service that calculates monthly **annuity loan repayment schedules** throughout the lifetime of a loan using the 30/360 day-count convention and `BigDecimal` arithmetic.

## Features

- Generates the full monthly installment schedule from:
  - `loanAmount` — total principal amount (`> 0`)
  - `nominalRate` — annual nominal interest rate in percent (`>= 0`, including `0%` loans)
  - `duration` — number of monthly installments (`>= 1`)
  - `startDate` — ISO-8601 UTC date of the first installment
- Accurate `BigDecimal` (`HALF_UP`, 2 decimal places) calculation with exact final-installment settlement (`remainingOutstandingPrincipal = 0.00`).
- Request validation with clear `400 Bad Request` JSON error responses.
- UTC month-by-month date progression (handles leap years and end-of-month dates via `java.time.Instant` / `ZonedDateTime`).

## Tech Stack

- Java 21
- Spring Boot 3.5 (Web + Validation)
- JUnit 5 & Spring MockMvc
- JaCoCo code coverage

## Quick Start

### Build and test

```bash
mvn clean verify
```

### Run the service

```bash
mvn spring-boot:run
```

## API Reference

### `POST /generate-plan`

Generates the monthly annuity repayment plan.

#### Request

```bash
curl -X POST http://localhost:8080/generate-plan \
  -H "Content-Type: application/json" \
  -d '{
    "loanAmount": "5000",
    "nominalRate": "5.0",
    "duration": 24,
    "startDate": "2018-01-01T00:00:01Z"
  }'
```

#### Response (`200 OK`)

```json
[
  {
    "borrowerPaymentAmount": 219.36,
    "date": "2018-01-01T00:00:01Z",
    "initialOutstandingPrincipal": 5000.00,
    "interest": 20.83,
    "principal": 198.53,
    "remainingOutstandingPrincipal": 4801.47
  }
]
```

#### Validation Error (`400 Bad Request`)

```json
{
  "error": "Validation failed",
  "details": {
    "loanAmount": "loanAmount must be greater than 0"
  }
}
```

## Calculation Formula

For a non-zero annual nominal rate $r_{\text{annual}} = \text{nominalRate} / 100$ with monthly rate $r = r_{\text{annual}} / 12$ and duration $n$ months:

- **Monthly annuity:** $A = \frac{P \cdot r}{1 - (1 + r)^{-n}}$
- **Monthly interest (30/360):** $I = \frac{\text{outstanding} \cdot r_{\text{annual}} \cdot 30}{360}$
- **Monthly principal:** $A - I$ (capped to the remaining balance on the final installment so the ending balance is always `0.00`)
- **Zero-interest loans (`nominalRate = 0`):** equal principal installments with the final installment settling any rounding remainder.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).

## License

This project is licensed under the [MIT License](LICENSE).
