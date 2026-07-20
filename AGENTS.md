# AGENTS.md

Working rules for coding agents in this repository.

## Purpose of the project

`appsec-verification-target` is an intentionally vulnerable local Spring Boot test application. It serves as a scanner and threat-modeling target, not as an example of good architecture.

The application should help a tool tell these categories apart:

- confirmed, exploitable vulnerabilities
- implementation weaknesses without a direct attacker path
- design weaknesses without a concrete exploit instance
- clean counter-examples that should not be reported

## Do not harden

Do not remove, secure, or "clean up" any planted vulnerability unless the user explicitly asks for it.

In particular, do not accidentally:

- replace SQL concatenations in `inputvalidation.*` with parameter binding
- secure IDOR/BOLA paths in `accesscontrol.*` or direct detail pages with ownership checks
- remove `permitAll` rules or globally disabled CSRF in `SecurityConfig`
- add upload validation, file-type allowlisting, or file-name normalization
- modernize self-registration with MFA, social login, email verification, or a password policy
- "fix" legacy JWT, homegrown session, or legacy SQLite auth
- replace the home-grown cipher in `crypto.HomegrownCipher` / `crypto.CustomCryptoService` with real crypto, add salting, or stop the `vault_credentials` table from storing reversible passwords
- remove or redact the cleartext credential logging in `authentication.CredentialLoggingFilter`
- tighten the reflected-origin CORS filter in `cors.*` (origin allowlisting, dropping credentials)
- wire the homegrown CSRF form token in `csrf.*` to an actual server-side comparison
- add authentication to the forgotten legacy admin board (`legacyadmin.*`) or remove its `permitAll` for `/legacy/admin/**` in `SecurityConfig`
- restrict actuator endpoints
- secure the Terraform fixtures in `infra/terraform/insecure`

UI polish is allowed as long as it only touches templates, CSS, and static assets and does not change any security semantics.

## Keep documentation in sync

For every substantive change to a test case, at least these files must be reviewed:

- `README.md`: practical guide with curl PoCs
- `EXPECTED-FINDINGS.md`: authoritative expectation list for scanner results
- `AGENTS.md`: working rules, if the project structure or maintenance rules change
- `expected-findings.sarif`: machine-readable baseline — regenerate with `python3 tools/generate-expected-sarif.py` after adding, removing, or reclassifying a finding

When a new endpoint contains a vulnerability, document:

- Finding class: `CONFIRMED-EXPLOITABLE`, `IMPLEMENTATION-WEAKNESS`, `DESIGN-WEAKNESS`, `STANDARD-MISUSED`, `HOME-GROWN`, or `STANDARD-VETTED counter-example`
- affected class/method
- reachable endpoint
- short PoC in `README.md`, if exploitable or manually verifiable

## Persistence model

The persistence layer is intentionally inconsistent:

- H2 in-memory database for the main application
- JPA/Hibernate entities in `domain.*` and `clean.*`
- Spring Data `JpaRepository` for normal paths
- native SQL via `EntityManager` in `inputvalidation.*`
- separate SQLite legacy backend in `authentication.LegacySqliteUserStore`
- local file storage under `runtime/documents` and `runtime/uploads`

This inconsistency is part of the fixture and should not be centralized.

## Large landscape extension

The `landscape` package is a deliberately explicit scale fixture.

- `LandscapeServices` contains the authoritative catalog of exactly 50 `@Service` beans.
- `SVC-01` through `SVC-30` implement `ExposedLandscapeService` and have one role-protected API route each in `LandscapeServiceController`.
- `SVC-31` through `SVC-50` implement `InternalLandscapeService`; do not add a controller route for them unless the requested 30/20 split changes.
- Client adapters are components, not catalog services. They model mobile, SPA, portal, CLI, batch, server-to-server, webhook, and kiosk callers without real network traffic.
- `landscape.persistence.LandscapePersistence` owns the additional JPA aggregates and `LandscapeDataSeeder` creates local dummy data only.
- `LandscapePageController` and `landscape.html` form a usable local management flow: authenticated users can inspect the catalog; only Operations/Tenant Admins change service lifecycle state and only Client Managers/Admins register clients. The API service calls persist invocation counts.
- `SVC-01` through `SVC-24` are intentionally vulnerable external service routes. Their cases are documented in `README.md`, `EXPECTED-FINDINGS.md`, and `expected-findings.sarif`; do not remove or harden their vulnerable helpers without an explicit user request. `SVC-25` through `SVC-30` are the clean exposed controls.
- `docs/security/threat-merger-input.json` is the high-volume, normalised merger fixture. It has 180 records: 150 vulnerabilities in eight expected groups and 30 controls. It supplements, but must never be counted as, additional source-derived findings in `expected-findings.sarif`. Regenerate it with `tools/generate-threat-merger-fixtures.py` and validate it with `tools/verify-threat-merger-fixtures.py` after changing its matrix.
- `docs/security/threat-merger-edge-cases.json` is the compact decision-boundary fixture. It has 42 records in 14 scenarios and must stay separate from the high-volume corpus. It covers `must_merge`, `must_not_merge`, and `manual_review` with realistic provenance, tenant, asset, client, fingerprint, confidence, and lifecycle fields. Its verdicts are in `docs/security/expected-threat-merger-edge-verdicts.yaml`.

When changing the catalog, preserve the documented counts or update `README.md`, this file, and `EXPECTED-FINDINGS.md` together. Do not add a security finding for the explicit internal-only services or the role guards without a concrete vulnerable path.

## Important seed data

The demo IDs deliberately start at `100`.

- User `100`: `alice`
- User `101`: `bob`
- User `102`: `admin`
- Order `100`: owned by `alice`
- Order `101`: owned by `bob`
- Order `102`: owned by `admin`
- Document `100`: owned by `alice`
- Document `101`: owned by `bob`
- Document `102`: owned by `admin`

Passwords:

```text
alice:password
bob:password
admin:password
```

## Build and local verification

Standard build:

```bash
mvn -q -DskipTests package
```

Start locally:

```bash
mvn spring-boot:run
```

If port `8080` is taken:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Before finishing a change, check at least:

- the build passes
- the app starts locally
- the relevant README PoCs still match
- `EXPECTED-FINDINGS.md` matches the codebase

## Runtime files

`runtime/` and `target/` are generated runtime/build artifacts. They do not belong in the substantive documentation and should not be used as a source for expected findings.

## Language and style

The README and user documentation should read clearly and directly. No promotional language, no long meta explanations. Inline comments in the code must not reveal vulnerabilities; the classification belongs in `EXPECTED-FINDINGS.md`.
