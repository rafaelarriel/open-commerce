# Project commands

[Português brasileiro](COMMANDS.pt-BR.md)

These are the currently available commands. Development requires Node.js, npm and a Java 25 JDK. On Windows, the Maven Wrapper uses the JDK in `.toolchain/jdk-25*` when available; otherwise, set `JAVA_HOME`. On macOS and Linux, set `JAVA_HOME` to a compatible JDK 25. See the [development guide](DEVELOPMENT.md).

## Repository-root commands

| Command | What it does |
| --- | --- |
| `npm run setup` | Runs `npm install` and installs npm dependencies for the current workspaces. |
| `npm ci` | Installs dependencies according to `package-lock.json` for a reproducible installation. |
| `npm run dev:frontend` | Starts the frontend development server. Start the backend separately. |
| `npm test` | Runs the frontend tests. |
| `npm run lint` | Checks frontend TypeScript types; ESLint is not configured yet. |
| `npm run lint:backend` | Checks Java formatting and Checkstyle rules in the backend. |
| `npm run format:backend` | Automatically formats backend Java files with Spotless and Google Java Format. |
| `npm run build` | Compiles TypeScript and produces the frontend production build in `frontend/dist`. |
| `npm run clean` | Removes the generated artifacts listed below. Stop development servers first. |

The root `test`, `lint` and `build` commands currently cover **only the frontend**. The `npm run dev` command for starting everything and the Electron application have not been implemented yet.

`npm run clean` removes `backend/target`, `frontend/dist`, `frontend/tsconfig.tsbuildinfo`, and `build/generated-spring-modulith`. It preserves source files, `backend/data` (local database), `.toolchain` (local JDK), and `node_modules` (dependencies). The relevant commands recreate removed artifacts when needed; `npm run build` creates `frontend/dist`.

## Backend

Enter the `backend` directory before running these commands. On Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run  # Starts the backend with local H2 by default.
.\mvnw.cmd test             # Runs backend tests.
.\mvnw.cmd package          # Runs tests and produces target/application.jar.
.\mvnw.cmd clean            # Removes target.
```

On macOS or Linux, replace `.\mvnw.cmd` with `sh mvnw`, for example:

```sh
cd backend
sh mvnw spring-boot:run
```

Start the backend and frontend in separate terminals. Open the address printed by Vite in your browser. Stop each server with `Ctrl+C` in its terminal.
