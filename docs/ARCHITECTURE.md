# Architecture

[Português brasileiro](ARCHITECTURE.pt-BR.md)

OpenCommerce is intended to be a modular monolith. Spring Boot owns authoritative business logic and persistence. React supplies a shared browser and desktop presentation; Electron owns desktop lifecycle, process supervision, operating-system integration and distribution. No business modules have been implemented yet.

Local and desktop execution use persistent H2; server deployments use PostgreSQL. Flyway owns schema evolution. A desktop backend must bind to loopback, use an ephemeral port and require a per-session secret; the secret must remain in the Electron main process. The renderer should receive only a narrow health operation through an isolated preload bridge. Loopback binding alone is not authentication.

```mermaid
graph LR
  Browser --> React
  Electron --> React
  React --> Backend[Spring Boot modular monolith]
  Backend --> H2
  Backend --> PostgreSQL
```

The desktop launcher must wait for an authenticated health response, capture logs, and stop its child process on shutdown. Bundled runtimes must match the target OS and CPU and include their license notices. Full user authentication, public deployment, business modules and installer signing remain future work.
