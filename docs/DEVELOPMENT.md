# Development

[Português brasileiro](DEVELOPMENT.pt-BR.md)

The implementation is not yet complete. The intended prerequisites are a Java 25 JDK and a current Node.js LTS release. Docker is optional for local H2 development and required for PostgreSQL container tests. No system-wide software should be installed by project scripts.

On Windows, the Maven Wrapper prefers a Java 25 JDK in `.toolchain/jdk-25*` when present; this only affects the wrapper process and does not change system settings. Otherwise, set `JAVA_HOME` to a Java 25 JDK. On macOS and Linux, set `JAVA_HOME` to a Java 25 JDK for that platform. The local JDK is ignored by Git and must be installed separately on other machines. From the repository root, run `npm ci`, `npm test`, `npm run lint`, and `npm run build` for the current frontend. The current lint command runs the TypeScript checker only. Run the backend from its own directory with `mvnw.cmd spring-boot:run` on Windows or `sh mvnw spring-boot:run` on macOS/Linux. Run backend tests with the same wrapper and the `test` goal. The default profile uses a local H2 file. Start the web frontend with `npm run dev:frontend` and open the address Vite prints.

The Electron application, unified orchestration commands and desktop packaging are not implemented. The current root test and build commands cover the frontend only; run backend checks separately.

The proposed desktop project includes an `electron-builder.yml` configuration that copies the root `NOTICE` to the packaged resources directory. When desktop packaging is implemented, run Electron Builder with `desktop` as its project directory and retain this configuration in every packaging path. Review and include all applicable third-party license and attribution notices separately; this project notice does not replace them. No desktop package has yet been built to verify its contents.

The Maven Wrapper uses the official `only-script` distribution: it downloads Maven 3.9.11 when it is not already cached and does not require a `maven-wrapper.jar` in the repository. The first run requires access to the configured Maven distribution URL, and dependency downloads also require repository access.

The backend CI caches the Wrapper distribution and retries its preparation up to three times, with verbose download output. If downloading still fails, inspect the HTTP or network error in the `Prepare Maven Wrapper` step; a successful retry is not guaranteed, and Maven dependencies also require access to their repositories.

The backend uses Lombok `@Getter` with an explicitly configured Maven annotation processor. Configure your IDE for Lombok and annotation processing if generated methods are not recognized. Custom getters, such as Partner's defensive copy of kinds, remain explicit.

Run `npm run format:backend` from the root to format production and test Java sources, then `npm run lint:backend` to check formatting, indentation, tabs, and the 120-character line limit (package and import declarations are exempt). Spotless cannot split every long string automatically; adjust such lines manually. `npm run lint` still checks the frontend only. `mvnw verify` in the backend runs tests and both style checks; CI runs that goal. Windows uses `mvnw.cmd`, while macOS/Linux can use `sh mvnw`.

Stop the development servers, then run `npm run clean` from the repository root to remove backend build output, the frontend production build and TypeScript build cache, and generated Spring Modulith documentation. These artifacts are recreated when needed by the relevant backend or frontend commands. The local database, Java toolchain, dependencies and source files are preserved. The frontend development server does not itself recreate the production `dist` directory; use `npm run build` for that.

Windows, macOS and Linux builds should use the Maven Wrapper and npm workspace commands. Desktop packaging must run with a Java runtime for the target operating system and architecture. Unsigned installers may trigger operating-system security warnings; macOS distribution additionally requires signing and notarization.
