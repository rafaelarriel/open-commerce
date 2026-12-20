# Architecture

The frontend shell, routing, themes and localization are described in [Frontend foundation](FRONTEND.md). Business pages and Electron integration remain future work.

[Português brasileiro](ARCHITECTURE.pt-BR.md)

OpenCommerce is a modular monolith. Spring Boot owns authoritative business logic and persistence. React supplies presentation; Electron desktop integration remains future work. Business modules are organized by feature, with only needed layer subpackages. Each declares allowed dependencies in package-info.java; internal packages are encapsulated and inter-module calls use root-level public APIs and data contracts. Partner calls ContactApi, and Contact has no dependency on Partner. Partner exclusively owns its optional contact, enforced by a unique foreign key. Domain-specific enums are nested in their entity unless a concrete need warrants sharing them, and are persisted as strings. See [API](API.md) and [decision](adr/001-partner-contact.md).

Local and desktop execution use persistent H2; server deployments use PostgreSQL. Flyway owns schema evolution. A desktop backend must bind to loopback, use an ephemeral port and require a per-session secret; the secret must remain in the Electron main process. The renderer should receive only a narrow health operation through an isolated preload bridge. Loopback binding alone is not authentication.

Catalog manages items and units of measure and depends on Partner only through PartnerApi. New manufacturer assignments require an active manufacturer. The reverse role-removal constraint is deferred as described in [ADR 002](adr/002-catalog-manufacturer-integrity.md).

Catalog custom attributes use reusable definitions, typed relational value columns and selection link records. Item filters use correlated existence queries before pagination; attribute definitions serialize changes and assignments through a database row lock.

ItemSupplier belongs to Catalog and references Item and Partner by foreign keys. PartnerApi validates supplier eligibility. Relationship writes lock the item row before changing preferences; the database also enforces unique pairs and forbids inactive preferred relationships. Direct SQL can bypass the one-preferred application rule. Later supplier role removal remains deferred like manufacturer role removal.

```mermaid
graph LR
  Browser --> React
  Electron --> React
  React --> Backend[Spring Boot modular monolith]
  Catalog --> PartnerApi
  Backend --> H2
  Backend --> PostgreSQL
```

The desktop launcher must wait for an authenticated health response, capture logs, and stop its child process on shutdown. Bundled runtimes must match the target OS and CPU and include their license notices. Full user authentication, public deployment and installer signing remain future work.
