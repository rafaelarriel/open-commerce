# Comandos do projeto

[English](COMMANDS.md)

Estes são os comandos disponíveis atualmente. Para desenvolvimento, instale Node.js e npm e tenha um JDK Java 25. No Windows, o Maven Wrapper usa o JDK em `.toolchain/jdk-25*` quando disponível; caso contrário, configure `JAVA_HOME`. No macOS e no Linux, configure `JAVA_HOME` para um JDK 25 compatível. Consulte o [guia de desenvolvimento](DEVELOPMENT.pt-BR.md).

## Comandos na raiz do repositório

| Comando | O que faz |
| --- | --- |
| `npm run setup` | Executa `npm install` e instala as dependências npm dos workspaces atuais. |
| `npm ci` | Instala as dependências conforme o `package-lock.json`; adequado para uma instalação reproduzível. |
| `npm run dev:frontend` | Inicia o servidor de desenvolvimento do frontend. Execute o backend separadamente. |
| `npm test` | Executa os testes do frontend. |
| `npm run lint` | Verifica os tipos TypeScript do frontend; ainda não executa ESLint. |
| `npm run lint:backend` | Verifica a formatação Java e as regras do Checkstyle no backend. |
| `npm run format:backend` | Formata automaticamente os arquivos Java do backend usando Spotless e Google Java Format. |
| `npm run build` | Compila o TypeScript e gera o build de produção do frontend em `frontend/dist`. |
| `npm run clean` | Remove os arquivos gerados listados abaixo. Encerre os servidores antes de executar. |

Os comandos da raiz `test`, `lint` e `build` cobrem **somente o frontend** neste momento. O comando `npm run dev` para iniciar tudo e o aplicativo Electron ainda não foram implementados.

O `npm run clean` remove `backend/target`, `frontend/dist`, `frontend/tsconfig.tsbuildinfo` e `build/generated-spring-modulith`. Ele preserva o código-fonte, `backend/data` (banco local), `.toolchain` (JDK local) e `node_modules` (dependências). Os arquivos removidos são recriados pelos comandos correspondentes quando necessários; `frontend/dist` é criado por `npm run build`.

## Backend

Entre no diretório `backend` antes de executar os comandos. No Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd spring-boot:run  # Inicia o backend com H2 local por padrão.
.\mvnw.cmd test             # Executa os testes do backend.
.\mvnw.cmd package          # Executa os testes e gera target/application.jar.
.\mvnw.cmd clean            # Remove target.
```

No macOS ou Linux, substitua `.\mvnw.cmd` por `sh mvnw`, por exemplo:

```sh
cd backend
sh mvnw spring-boot:run
```

O backend e o frontend devem ser iniciados em terminais separados. Abra no navegador o endereço informado pelo Vite. Para encerrar cada servidor, use `Ctrl+C` no respectivo terminal.
