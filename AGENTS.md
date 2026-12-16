# Agent instructions

- Read the relevant documentation and existing code before changing the system.
- Keep business logic in the Spring Boot modular monolith; use package-by-feature and verify module boundaries.
- Declare entity-specific enums inside their entity unless a concrete architectural requirement justifies a standalone enum; persist enum names as strings.
- Contact is an independent module. Other modules use its public API, never its internal repository; Partner owns its optional contact exclusively.
- React is a presentation client. Electron owns lifecycle and OS integration, not business rules.
- Use Flyway migrations, BIGINT/Long technical identifiers, sequences, independent numeric commercial codes, and BigDecimal for money. Do not assume sequences are gapless.
- Keep desktop services loopback-bound and authenticated with a per-session credential; protect IPC and never expose privileged APIs to the renderer.
- Write English code, maintain documentation in English and Brazilian Portuguese, add focused behavioral tests, and update affected documentation.
- Propose and document architectural changes instead of silently introducing them.
- A change is done when relevant checks pass and limitations are documented. Report actual test results honestly.
