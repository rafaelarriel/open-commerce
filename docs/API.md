# Partner API

[Português brasileiro](API.pt-BR.md)

With the backend running under the `local` profile, open the interactive interface at `http://localhost:8080/swagger-ui/index.html` and the OpenAPI specification at `http://localhost:8080/v3/api-docs`. Documentation is disabled by default for other profiles; the interface sends real requests and can modify data.

`POST /partners` creates a partner and returns 201 with a Location header. `GET /partners` lists partners, `GET /partners/{id}` retrieves one, `PUT /partners/{id}` replaces its editable representation, and `DELETE /partners/{id}` deactivates it while retaining its contact. Missing partners return 404.

Requests require a nonblank `name`, `personType` (`INDIVIDUAL` or `LEGAL_ENTITY`) and a nonempty `kinds` set (`BUYER`, `SUPPLIER`, `MANUFACTURER`). `tradeName`, `document` and `contact` are optional. Contact accepts optional `email` and `phone`; whitespace is trimmed and blank values become null. Email syntax is validated; phone is a string and is not globally unique. When both values are absent no contact is stored.

PUT is full replacement: an omitted, null or empty contact removes the existing contact; a supplied contact updates it or creates one. Responses contain the nested contact or null. There are no public Contact endpoints. A partner is active by default and updates do not reactivate it.

```json
{"name":"ABC Industries","personType":"LEGAL_ENTITY","kinds":["SUPPLIER","MANUFACTURER"],"contact":{"email":"contact@example.com","phone":"35999999999"}}
```

## Catalog

Items use `POST` and `GET /api/v1/catalog/items`, `GET` and `PUT /api/v1/catalog/items/{id}`, and `PATCH /api/v1/catalog/items/{id}/status` with `{"active":true}` or false. Units use the same operations under `/api/v1/catalog/units-of-measure`. No physical delete is available. Creation needs only an item name; omitted kind and unit default to PRODUCT and UN. PUT replaces all editable fields: omitted optional fields become null and omitted kind or unit become PRODUCT or UN. Status is managed separately.

List endpoints accept `page` (zero-based), `size` (1–100), `sort` (field,asc or field,desc), `search` and `active`. Items additionally accept `kind`, `manufacturerId` and `unitOfMeasureId`. Results use Spring Data PagedModel and default to ascending ID. Search covers item name, code, SKU and barcode, or unit name and code. SKU and barcode uniqueness is case-sensitive; blank values become null. Unit codes are trimmed and uppercase. Prices are decimal with up to 17 integer digits and two fractional digits. New or changed manufacturers must be active MANUFACTURER partners; removing that role later is not prevented. Existing inactive units remain usable on the same item, but cannot be newly assigned. UN cannot be renamed or deactivated.

Text limits: item name, SKU and barcode up to 255 characters; description up to 2,000; unit code up to 32 and unit name up to 255. Unique constraint violations return a generic 409 conflict.

## Custom attributes

Manage reusable definitions with `POST/GET /api/v1/catalog/attributes`, `GET/PUT /api/v1/catalog/attributes/{id}` and `PATCH /api/v1/catalog/attributes/{id}/status`. Definitions accept `code`, `name`, optional `description` and `kind`: TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, SELECT or MULTI_SELECT. Codes are trimmed and uppercased. Kind cannot change while options or assignments exist. Deactivation preserves existing values.

Selection definitions support `POST/GET /attributes/{attributeId}/options`, `GET/PUT /attributes/{attributeId}/options/{id}` and `PATCH /attributes/{attributeId}/options/{id}/status`, under the same catalog prefix. Options use `label`, `value`, and integer `position`; listing orders by position and ID. Only selection kinds accept options.

Use `GET /items/{itemId}/attributes`, `PUT /items/{itemId}/attributes/{attributeId}` with `{"value":...}`, and `DELETE` on the same assignment URL. SELECT takes one numeric option ID; MULTI_SELECT takes a nonempty array of distinct IDs. Scalars use their native JSON type; dates use ISO text. DECIMAL supports up to 13 integer and six fractional digits. Item creation can include `attributes:[{"attributeId":1,"value":false}]`; assignments are atomic with creation. Item detail includes attributes, whereas list entries remain lightweight. Item PUT leaves assignments unchanged.

Filter items using repeated `attributeFilter` parameters with `id:operator:value`, for example `attributeFilter=12:gte:0.25&attributeFilter=13:eq:false`. Filters combine with AND before pagination. TEXT supports `eq` and case-insensitive `contains`; INTEGER, DECIMAL, DATE and DATETIME support `eq`, `gt`, `gte`, `lt`, `lte`; BOOLEAN and SELECT support `eq`; MULTI_SELECT supports `contains` with an option ID. Dates and local datetimes use ISO formats. Attribute values use typed columns and selection links rather than JSON storage.

The service validates typed-value and selection cardinality; those rules are not fully enforced against direct SQL writes. PostgreSQL and all combinations of concurrent operations have not yet been validated. The existing manufacturer integrity limitation remains documented in ADR 002.
