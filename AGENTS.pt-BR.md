# Instruções para agentes

- Leia a documentação e o código relevantes antes de modificar o sistema.
- Mantenha a lógica de negócio no monólito modular Spring Boot; use pacotes por funcionalidade e verifique os limites dos módulos.
- Organize módulos por funcionalidade e seus subpacotes necessários por camada. Declare dependências permitidas em package-info.java; exponha apenas APIs e contratos necessários na raiz do módulo e mantenha a implementação interna.
- Declare enums específicos de uma entidade dentro dela, salvo necessidade arquitetural concreta; persista seus nomes como strings.
- Contact é um módulo independente. Outros módulos usam sua API pública, nunca seu repositório interno; Partner possui exclusivamente seu contato opcional.
- React é um cliente de apresentação. O Electron controla o ciclo de vida e a integração com o sistema operacional, sem regras de negócio.
- Use migrações Flyway, identificadores técnicos BIGINT/Long, sequências, códigos comerciais numéricos independentes e BigDecimal para dinheiro. Não presuma que sequências sejam contínuas.
- Restrinja serviços desktop ao loopback e autentique-os com um segredo por sessão; proteja IPC e nunca exponha APIs privilegiadas ao renderizador.
- Escreva código em inglês, mantenha a documentação em inglês e português brasileiro, crie testes focados no comportamento e atualize a documentação afetada.
- Formate o Java do backend com `npm run format:backend` e verifique com `npm run lint:backend`; `npm run lint` cobre apenas o frontend.
- Proponha e documente mudanças arquiteturais, sem introduzi-las silenciosamente.
- Uma alteração está pronta quando as verificações relevantes passam e as limitações estão documentadas. Informe os resultados reais dos testes com honestidade.
