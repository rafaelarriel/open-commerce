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
