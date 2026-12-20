# Future domain model

[Português brasileiro](DOMAIN_MODEL.pt-BR.md)

Partner, Contact and Catalog (including custom attributes) are implemented.

Partner represents an individual or legal entity with a set of `Partner.Kind` roles BUYER, SUPPLIER and MANUFACTURER. Its fields are id, code, name, optional trade name, `Partner.PersonType`, roles, optional document and contactId, active, createdAt and updatedAt. Person types are INDIVIDUAL and LEGAL_ENTITY. Contact is an independent module containing id, optional email and phone, createdAt and updatedAt; it has no commercial code or partner reference. A partner owns at most one exclusive contact. Blank contact fields normalize to null; no empty contact is stored. Contact data survives deactivation.

Catalog is a module, not a persistent entity. Item has id, code, name, optional description, SKU, barcode, manufacturer and sale price, kind, unit of measure, active, createdAt and updatedAt. Item kinds are PRODUCT and SERVICE. Only the name requires manual entry; IDs and codes are generated, product and unit are defaults and items start active. SKU and barcode are strings, blank values normalize to null and non-null values are unique. A manufacturer references a Partner with the MANUFACTURER role. Stock does not belong on Item.

Attribute defines reusable custom fields; ItemAttribute holds an item-specific typed value; AttributeOption holds selection choices. Kinds are TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, SELECT and MULTI_SELECT. Scalar values use typed relational columns; selections use ItemAttributeOption links. Composite foreign keys enforce option ownership. See [API](API.md) for filter syntax and lifecycle.

```mermaid
erDiagram
  PARTNER o|--o| CONTACT : owns
  PARTNER ||--o{ ITEM : manufactures
  ITEM ||--o{ ITEM_SUPPLIER : has
  PARTNER ||--o{ ITEM_SUPPLIER : supplies
  ITEM ||--o{ ITEM_ATTRIBUTE : has
  ATTRIBUTE ||--o{ ITEM_ATTRIBUTE : defines
  ATTRIBUTE ||--o{ ATTRIBUTE_OPTION : offers
  ITEM_ATTRIBUTE ||--o{ ITEM_ATTRIBUTE_OPTION : selects
  ATTRIBUTE_OPTION ||--o{ ITEM_ATTRIBUTE_OPTION : selected
  UNIT_OF_MEASURE ||--o{ ITEM : measures
```

Use BIGINT and Java Long technical identifiers, sequences, separately generated numeric commercial codes, concurrency-safe generation, BigDecimal for money, explicit database constraints and Flyway migrations. Sequences are not gapless. Avoid UUIDs without a concrete requirement.
