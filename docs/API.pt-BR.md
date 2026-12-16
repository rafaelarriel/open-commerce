# API de parceiros

[English](API.md)

`POST /partners` cria um parceiro e retorna 201 com cabeçalho Location. `GET /partners` lista parceiros, `GET /partners/{id}` consulta um, `PUT /partners/{id}` substitui sua representação editável e `DELETE /partners/{id}` o desativa preservando o contato. Parceiros inexistentes retornam 404.

As requisições exigem `name` não vazio, `personType` (`INDIVIDUAL` ou `LEGAL_ENTITY`) e um conjunto não vazio de `kinds` (`BUYER`, `SUPPLIER`, `MANUFACTURER`). `tradeName`, `document` e `contact` são opcionais. Contact aceita `email` e `phone` opcionais; espaços nas extremidades são removidos e valores vazios tornam-se null. A sintaxe do email é validada; telefone é uma string e não é globalmente único. Sem ambos os valores, não é armazenado contato.

PUT é uma substituição completa: contato omitido, nulo ou vazio remove o contato existente; um contato informado atualiza ou cria o registro. As respostas contêm o contato aninhado ou null. Não há endpoints públicos de Contact. Um parceiro é criado ativo e atualizações não o reativam.

```json
{"name":"ABC Industries","personType":"LEGAL_ENTITY","kinds":["SUPPLIER","MANUFACTURER"],"contact":{"email":"contact@example.com","phone":"35999999999"}}
```
