# Agent instructions

- Read the relevant documentation and existing code before changing the system.
- Keep business logic in the Spring Boot modular monolith; use package-by-feature and verify module boundaries.
- Organize business modules by feature and their required subpackages by layer. Declare allowed module dependencies in package-info.java; expose only needed root-level module APIs and contracts and keep implementation packages internal.
- Declare entity-specific enums inside their entity unless a concrete architectural requirement justifies a standalone enum; persist enum names as strings.
- Contact is an independent module. Other modules use its public API, never its internal repository; Partner owns its optional contact exclusively.
- React is a presentation client. Electron owns lifecycle and OS integration, not business rules.
- Organize frontend by feature; use the shared Graphite & Indigo semantic tokens, Lucide icons and localized English/pt-BR strings. Derive navigation from the router and preserve the narrow desktop bridge. Follow docs/FRONTEND.md for pages, dialogs and API conventions.
- Use Flyway migrations, BIGINT/Long technical identifiers, sequences, independent numeric commercial codes, and BigDecimal for money. Do not assume sequences are gapless.
- Keep desktop services loopback-bound and authenticated with a per-session credential; protect IPC and never expose privileged APIs to the renderer.
- Write English code, maintain documentation in English and Brazilian Portuguese, add focused behavioral tests, and update affected documentation.
- Format backend Java with `npm run format:backend` and verify it with `npm run lint:backend`; `npm run lint` covers the frontend only.
- Propose and document architectural changes instead of silently introducing them.
- A change is done when relevant checks pass and limitations are documented. Report actual test results honestly.
