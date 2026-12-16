# Partner API

[Português brasileiro](API.pt-BR.md)

With the backend running under the `local` profile, open the interactive interface at `http://localhost:8080/swagger-ui/index.html` and the OpenAPI specification at `http://localhost:8080/v3/api-docs`. Documentation is disabled by default for other profiles; the interface sends real requests and can modify data.

`POST /partners` creates a partner and returns 201 with a Location header. `GET /partners` lists partners, `GET /partners/{id}` retrieves one, `PUT /partners/{id}` replaces its editable representation, and `DELETE /partners/{id}` deactivates it while retaining its contact. Missing partners return 404.

Requests require a nonblank `name`, `personType` (`INDIVIDUAL` or `LEGAL_ENTITY`) and a nonempty `kinds` set (`BUYER`, `SUPPLIER`, `MANUFACTURER`). `tradeName`, `document` and `contact` are optional. Contact accepts optional `email` and `phone`; whitespace is trimmed and blank values become null. Email syntax is validated; phone is a string and is not globally unique. When both values are absent no contact is stored.

PUT is full replacement: an omitted, null or empty contact removes the existing contact; a supplied contact updates it or creates one. Responses contain the nested contact or null. There are no public Contact endpoints. A partner is active by default and updates do not reactivate it.

```json
{"name":"ABC Industries","personType":"LEGAL_ENTITY","kinds":["SUPPLIER","MANUFACTURER"],"contact":{"email":"contact@example.com","phone":"35999999999"}}
```
