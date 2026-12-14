# Future domain model

[Português brasileiro](DOMAIN_MODEL.pt-BR.md)

This document is a proposal; no domain entities have been implemented.

Partner represents an individual or legal entity with a set of BUYER, SUPPLIER and MANUFACTURER roles. Proposed fields are id, code, name, optional trade name, person type, roles, optional document, email and phone, active, createdAt and updatedAt. Person types are INDIVIDUAL and LEGAL_ENTITY.

Catalog is a module, not a persistent entity. Item has id, code, name, optional description, SKU, barcode, manufacturer and sale price, kind, unit of measure, active, createdAt and updatedAt. Item kinds are PRODUCT and SERVICE. Only the name requires manual entry; IDs and codes are generated, product and unit are defaults and items start active. SKU and barcode are strings, blank values normalize to null and non-null values are unique. A manufacturer references a Partner with the MANUFACTURER role. Stock does not belong on Item.

Attribute defines reusable custom fields; ItemAttribute holds an item-specific typed value; AttributeOption holds selection choices. Kinds are TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, SELECT and MULTI_SELECT. Prefer typed relational columns and support future filtering in both H2 and PostgreSQL.

```mermaid
erDiagram
  PARTNER ||--o{ ITEM : manufactures
  ITEM ||--o{ ITEM_ATTRIBUTE : has
  ATTRIBUTE ||--o{ ITEM_ATTRIBUTE : defines
  ATTRIBUTE ||--o{ ATTRIBUTE_OPTION : offers
  UNIT_OF_MEASURE ||--o{ ITEM : measures
```

Use BIGINT and Java Long technical identifiers, sequences, separately generated numeric commercial codes, concurrency-safe generation, BigDecimal for money, explicit database constraints and Flyway migrations. Sequences are not gapless. Avoid UUIDs without a concrete requirement.
