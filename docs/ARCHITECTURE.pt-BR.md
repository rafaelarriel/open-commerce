# Arquitetura

A estrutura do frontend, rotas, temas e localização estão descritos em [Fundamentos do frontend](FRONTEND.pt-BR.md). As telas de negócio e a integração Electron permanecem futuras.

O OpenCommerce é um monólito modular. O Spring Boot é responsável pela lógica de negócio autoritativa e pela persistência; o React fornece a apresentação e a integração desktop com Electron permanece futura. Os módulos são organizados por funcionalidade, com apenas os subpacotes de camada necessários. Cada módulo declara suas dependências permitidas em package-info.java; seus pacotes internos são encapsulados e as chamadas entre módulos usam APIs e contratos públicos na raiz. Partner chama ContactApi, e Contact não depende de Partner. Partner possui exclusivamente seu contato opcional, garantido por chave estrangeira única. Enums específicos de uma entidade ficam dentro dela, salvo necessidade concreta de compartilhamento, e são persistidos como strings. Consulte a [API](API.pt-BR.md) e a [decisão](adr/001-partner-contact.pt-BR.md).

As execuções local e desktop usam H2 persistente; implantações em servidor usam PostgreSQL. O Flyway controla a evolução do esquema. O backend desktop deve se limitar ao loopback, usar uma porta efêmera e exigir um segredo por sessão; o segredo deve permanecer no processo principal do Electron. O renderizador deve receber apenas uma operação de saúde restrita por meio de uma ponte preload isolada. O uso de loopback, por si só, não é autenticação.

Catalog gerencia itens e unidades de medida e depende de Partner somente por PartnerApi. Novas atribuições de fabricante exigem fabricante ativo. A restrição inversa de remoção do papel foi adiada conforme o [ADR 002](adr/002-catalog-manufacturer-integrity.pt-BR.md).

Os atributos personalizados de Catalog usam definições reutilizáveis, colunas relacionais tipadas e registros de seleção. Filtros de itens usam consultas de existência correlacionadas antes da paginação; alterações e atribuições de um atributo são serializadas por bloqueio da definição no banco.

ItemSupplier pertence a Catalog e referencia Item e Partner por chaves estrangeiras. PartnerApi valida a elegibilidade do fornecedor. Escritas de relacionamento bloqueiam a linha do item antes de alterar preferências; o banco também garante pares únicos e impede relação inativa preferida. SQL direto pode contornar a regra de um único preferido da aplicação. A remoção posterior do papel de fornecedor permanece adiada, assim como a de fabricante.

```mermaid
graph LR
  Navegador --> React
  Electron --> React
  React --> Backend[Monólito modular Spring Boot]
  Catalog --> PartnerApi
  Backend --> H2
  Backend --> PostgreSQL
```

O inicializador desktop deve aguardar uma resposta de saúde autenticada, registrar logs e encerrar seu processo filho ao fechar. O ambiente Java distribuído deve corresponder ao sistema operacional e à arquitetura do processador de destino e incluir seus avisos de licença. Autenticação de usuários, implantação pública, módulos de negócio e assinatura de instaladores permanecem como trabalhos futuros.
