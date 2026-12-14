# Arquitetura

O OpenCommerce foi concebido como um monólito modular. O Spring Boot é responsável pela lógica de negócio autoritativa e pela persistência. O React oferece a apresentação compartilhada entre navegador e desktop; o Electron é responsável pelo ciclo de vida, supervisão do processo, integração com o sistema operacional e distribuição. Nenhum módulo de negócio foi implementado até o momento.

As execuções local e desktop usam H2 persistente; implantações em servidor usam PostgreSQL. O Flyway controla a evolução do esquema. O backend desktop deve se limitar ao loopback, usar uma porta efêmera e exigir um segredo por sessão; o segredo deve permanecer no processo principal do Electron. O renderizador deve receber apenas uma operação de saúde restrita por meio de uma ponte preload isolada. O uso de loopback, por si só, não é autenticação.

```mermaid
graph LR
  Navegador --> React
  Electron --> React
  React --> Backend[Monólito modular Spring Boot]
  Backend --> H2
  Backend --> PostgreSQL
```

O inicializador desktop deve aguardar uma resposta de saúde autenticada, registrar logs e encerrar seu processo filho ao fechar. O ambiente Java distribuído deve corresponder ao sistema operacional e à arquitetura do processador de destino e incluir seus avisos de licença. Autenticação de usuários, implantação pública, módulos de negócio e assinatura de instaladores permanecem como trabalhos futuros.
