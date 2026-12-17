# API de parceiros

[English](API.md)

Com o backend executando no perfil `local`, acesse a interface interativa em `http://localhost:8080/swagger-ui/index.html` e a especificação OpenAPI em `http://localhost:8080/v3/api-docs`. A documentação fica desativada por padrão nos demais perfis; a interface envia requisições reais e pode alterar dados.

`POST /partners` cria um parceiro e retorna 201 com cabeçalho Location. `GET /partners` lista parceiros, `GET /partners/{id}` consulta um, `PUT /partners/{id}` substitui sua representação editável e `DELETE /partners/{id}` o desativa preservando o contato. Parceiros inexistentes retornam 404.

As requisições exigem `name` não vazio, `personType` (`INDIVIDUAL` ou `LEGAL_ENTITY`) e um conjunto não vazio de `kinds` (`BUYER`, `SUPPLIER`, `MANUFACTURER`). `tradeName`, `document` e `contact` são opcionais. Contact aceita `email` e `phone` opcionais; espaços nas extremidades são removidos e valores vazios tornam-se null. A sintaxe do email é validada; telefone é uma string e não é globalmente único. Sem ambos os valores, não é armazenado contato.

PUT é uma substituição completa: contato omitido, nulo ou vazio remove o contato existente; um contato informado atualiza ou cria o registro. As respostas contêm o contato aninhado ou null. Não há endpoints públicos de Contact. Um parceiro é criado ativo e atualizações não o reativam.

```json
{"name":"ABC Industries","personType":"LEGAL_ENTITY","kinds":["SUPPLIER","MANUFACTURER"],"contact":{"email":"contact@example.com","phone":"35999999999"}}
```

## Catálogo

Itens usam `POST` e `GET /api/v1/catalog/items`, `GET` e `PUT /api/v1/catalog/items/{id}` e `PATCH /api/v1/catalog/items/{id}/status` com `{"active":true}` ou false. Unidades usam as mesmas operações em `/api/v1/catalog/units-of-measure`. Não há exclusão física. Para criar um item basta o nome; tipo e unidade omitidos assumem PRODUCT e UN. PUT substitui os campos editáveis: campos opcionais omitidos tornam-se null e tipo ou unidade omitidos assumem PRODUCT ou UN. O status é alterado separadamente.

Listagens aceitam `page` (começa em zero), `size` (1–100), `sort` (campo,asc ou campo,desc), `search` e `active`. Itens também aceitam `kind`, `manufacturerId` e `unitOfMeasureId`. As respostas usam PagedModel do Spring Data, com ordenação padrão por ID crescente. A busca cobre nome, código comercial, SKU e código de barras do item, ou nome e código da unidade. SKU e código de barras são únicos com distinção de maiúsculas e minúsculas; valores vazios tornam-se null. Códigos de unidade são normalizados para maiúsculas e sem espaços nas extremidades. Preços são decimais com até 17 dígitos inteiros e duas casas decimais. Fabricantes novos ou alterados devem ser parceiros ativos com papel MANUFACTURER; a posterior remoção desse papel ainda não é impedida. Unidades inativas permanecem válidas no mesmo item, mas não podem ser atribuídas a outro. UN não pode ter código alterado nem ser desativada.

Limites de texto: nome, SKU e código de barras de item têm até 255 caracteres; descrição até 2.000; código de unidade até 32 e nome de unidade até 255. Violações de unicidade retornam conflito 409 com mensagem genérica.
