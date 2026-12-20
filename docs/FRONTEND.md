# Frontend foundation

[Português brasileiro](FRONTEND.pt-BR.md)

The React/Vite client uses a compact Graphite & Indigo theme. Colors are semantic CSS variables in `frontend/src/style.css`, including light/dark surfaces, primary, borders and status colors. Inter and Geist Mono are bundled locally; their font licenses are included in `frontend/public/licenses`. Lucide is the general-purpose icon set. The four-square SVG and Brand component represent OpenCommerce.

The shell has a global header, module navigation, contextual sidebar, workspace and live backend status. Navigation is configured centrally in `src/app/navigation.ts`; the current route determines the selected module and section. The sidebar preference, language and theme are stored locally. System theme follows the OS preference. Hash routing supports local files and preserves browser history; direct links use URLs such as `#/catalog/items`. Partner and Catalog destinations currently show development pages, not functional business screens. Do not present these as completed CRUD.

English and Brazilian Portuguese strings live in `src/locales`. Use translations for visible labels. Date and number helpers accept a locale; currency must be supplied independently and is not inferred from language. Theme tokens and focus indicators apply throughout the UI.

TanStack Query manages health polling and retries. `src/backend.ts` is the health boundary: it uses the existing narrow preload bridge if supplied, otherwise `VITE_BACKEND_URL` (default local backend). A successful response must contain `status: OK`. The project does not yet implement an Electron main process or preload bridge; desktop startup and packaging are unverified. Never expose Node or credentials to the renderer.

The foundation includes a shadcn-compatible Tailwind configuration and button, reusable status states, a confirmation dialog and a TanStack Table base. React Hook Form and Zod are installed for future forms; no form workflow is implemented yet. Add only necessary UI components. For future screens, use dedicated routes for complex entity view/create/edit, read-oriented detail views, sheets for short contextual forms, large dialogs for contextual selection and confirmation dialogs for consequential actions. Business-specific table columns, server pagination, filters and actions belong to the feature, not a generic CRUD framework. The current table is a rendering foundation and does not yet implement those controls.

Run `npm run dev:frontend`, `npm run test`, `npm run lint`, and `npm run build` at the repository root. Set `VITE_BACKEND_URL` for a different browser backend. TypeScript checking currently supplies the frontend lint command; it is not an ESLint rule suite.
