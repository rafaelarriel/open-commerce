# Modelo de domínio futuro

Partner, Contact e o núcleo de Catalog (Item e UnitOfMeasure) estão implementados. Atributos dinâmicos permanecem como propostas.

Partner representa uma pessoa física ou jurídica com um conjunto dos papéis `Partner.Kind` BUYER, SUPPLIER e MANUFACTURER. Seus campos são id, código, nome, nome fantasia opcional, `Partner.PersonType`, papéis, documento e contactId opcionais, ativo, createdAt e updatedAt. Os tipos de pessoa são INDIVIDUAL e LEGAL_ENTITY. Contact é um módulo independente com id, email e telefone opcionais, createdAt e updatedAt, sem código comercial ou referência a Partner. Cada parceiro possui no máximo um contato exclusivo. Campos de contato vazios são normalizados para null; não há contato vazio. A desativação preserva o contato.

Catalog é um módulo, não uma entidade persistente. Item contém id, código, nome, descrição, SKU, código de barras, fabricante e preço de venda opcionais, tipo, unidade de medida, ativo, createdAt e updatedAt. Os tipos são PRODUCT e SERVICE. Somente o nome exige entrada manual; IDs e códigos são gerados, produto e unidade são padrões e itens são criados ativos. SKU e código de barras são textos, valores vazios são normalizados para null e valores preenchidos são únicos. O fabricante referencia um Partner com o papel MANUFACTURER. Estoque não pertence a Item.

Attribute define campos personalizados reutilizáveis; ItemAttribute armazena um valor tipado específico de um item; AttributeOption armazena opções de seleção. Os tipos são TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, SELECT e MULTI_SELECT. Prefira colunas relacionais tipadas e permita filtragem futura em H2 e PostgreSQL.

```mermaid
erDiagram
  PARTNER o|--o| CONTACT : possui
  PARTNER ||--o{ ITEM : fabrica
  ITEM ||--o{ ITEM_ATTRIBUTE : possui
  ATTRIBUTE ||--o{ ITEM_ATTRIBUTE : define
  ATTRIBUTE ||--o{ ATTRIBUTE_OPTION : oferece
  UNIT_OF_MEASURE ||--o{ ITEM : mede
```

Use identificadores técnicos BIGINT e Long, sequências, códigos comerciais numéricos gerados separadamente, geração segura sob concorrência, BigDecimal para valores monetários, restrições explícitas e migrações Flyway. Sequências não são necessariamente contínuas. Evite UUIDs sem necessidade concreta.
