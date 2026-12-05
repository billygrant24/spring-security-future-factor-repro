# Spring Security 7 — `AllRequiredFactorsAuthorizationManager` Future `issuedAt` Reproducer

Minimal Spring Boot `4.2.0` (Spring Security `7.2.0`) reproducer demonstrating that `AllRequiredFactorsAuthorizationManager` grants authorization for a `FactorGrantedAuthority` whose `issuedAt` timestamp is in the future when `RequiredFactor#getValidDuration()` is configured.

## Run

```bash
./mvnw test
```

## Observed Result

`AllRequiredFactorsFutureIssuedAtTests#authorizeWhenFutureIssuedAtThenDenied` fails:

- `clock`: `2026-12-05T00:00:00Z`
- `validDuration`: `PT5M`
- `FactorGrantedAuthority#getIssuedAt()`: `2026-12-06T00:00:00Z` (`now + 24h`)
- Expected: `decision.isGranted() == false`
- Actual: `decision.isGranted() == true`
