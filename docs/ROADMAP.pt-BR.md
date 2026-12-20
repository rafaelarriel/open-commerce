# Roteiro

1. **Fundação técnica e integração desktop:** backend e navegador independentes, ciclo de vida desktop protegido, banco local persistente, builds reproduzíveis e testes.
2. **Módulo Partner:** parceiros podem ter múltiplos papéis; validação e persistência são testadas.
3. **Núcleo do catálogo:** cadastrar produtos e serviços com identificadores gerados e padrões apropriados. API inicial implementada; faltam validação em PostgreSQL e testes adicionais de concorrência.
4. **Atributos dinâmicos:** valores tipados e opções podem ser persistidos e filtrados. API inicial e testes H2 implementados; validação PostgreSQL permanece pendente.
5. **Telas de catálogo e parceiros:** usuários podem gerenciar as funcionalidades de domínio implementadas.
   O backend ItemSupplier acrescenta relacionamentos comerciais com fornecedores; permanecem pendentes a validação PostgreSQL e as telas.
6. **Melhorias na distribuição desktop:** pacotes assinados e testados nas plataformas, com atualizações documentadas.
7. **Estoque:** movimentações e saldos rastreáveis.
8. **Pedidos de compra e venda:** ciclos de vida comerciais validados.
9. **Funcionalidades financeiras e fiscais:** operações financeiras auditáveis e integrações fiscais.
