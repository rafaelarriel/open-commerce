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

## Fornecedores de itens

Use `POST/GET /api/v1/catalog/items/{itemId}/suppliers` e `GET/PUT /api/v1/catalog/items/{itemId}/suppliers/{supplierId}`; supplierId é o ID do Partner. Crie com `{"supplierId":12,"supplierSku":"00123","purchasePrice":485.00,"preferred":true}`. PUT substitui `supplierSku` e `purchasePrice` opcionais; status e preferência usam `PATCH .../{supplierId}/status` (`{"active":false}`) e `PATCH .../{supplierId}/preferred` (`{"preferred":true}` ou false). A relação é criada ativa; o SKU é aparado, vazio vira null e não é globalmente único. O preço é uma referência opcional não negativa, não custo de estoque ou preço histórico de transação.

Um Partner ativo com papel SUPPLIER é obrigatório para novas associações, reativação e seleção como preferido. Um item pode ter zero ou um relacionamento preferido. As alterações bloqueiam a linha do item na transação; escolher outro remove a preferência anterior, desativar remove a preferência e reativar não a restaura. Relações históricas sobrevivem à desativação ou remoção do papel do parceiro, ações que não são validadas inversamente e podem deixar a relação comercialmente inválida. O banco garante referências, par único item/fornecedor, preço não negativo e preferência apenas em relação ativa; a unicidade do preferido é garantida pelo bloqueio transacional na aplicação, não contra SQL direto arbitrário.

As listagens de fornecedores aceitam `page`, `size`, `sort`, `active`, `preferred` e `search` por SKU do fornecedor. A listagem de itens aceita `supplierId`, considerando relações ativas e combinando-se com atributos e demais filtros antes da paginação.

Na criação do item, é possível enviar a lista opcional `suppliers`, por exemplo `{"name":"Violão","suppliers":[{"supplierId":12,"supplierSku":"001","purchasePrice":45.90,"preferred":true},{"supplierId":13}]}`. Os parceiros devem estar cadastrados e elegíveis. No máximo uma entrada pode ser preferida; fornecedores duplicados são rejeitados. Item, atributos e associações são salvos na mesma transação: uma falha desfaz toda a criação. O PUT do item não altera fornecedores; use os endpoints específicos. A resposta da criação mantém o formato existente; consulte as associações no endpoint de fornecedores.

## Atributos personalizados

Gerencie definições reutilizáveis com `POST/GET /api/v1/catalog/attributes`, `GET/PUT /api/v1/catalog/attributes/{id}` e `PATCH /api/v1/catalog/attributes/{id}/status`. A definição recebe `code`, `name`, `description` opcional e `kind`: TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME, SELECT ou MULTI_SELECT. Códigos são normalizados em maiúsculas. O tipo não pode mudar enquanto existirem opções ou atribuições. A desativação preserva valores existentes.

Tipos de seleção permitem `POST/GET /attributes/{attributeId}/options`, `GET/PUT /attributes/{attributeId}/options/{id}` e `PATCH /attributes/{attributeId}/options/{id}/status`, sob o mesmo prefixo de catálogo. Opções usam `label`, `value` e `position` inteiro; a listagem ordena por posição e ID. Somente tipos de seleção aceitam opções.

Use `GET /items/{itemId}/attributes`, `PUT /items/{itemId}/attributes/{attributeId}` com `{"value":...}` e `DELETE` na mesma URL de atribuição. SELECT recebe um ID numérico de opção; MULTI_SELECT recebe uma lista não vazia de IDs distintos. Valores escalares usam seu tipo JSON; datas usam texto ISO. DECIMAL aceita até 13 dígitos inteiros e seis decimais. A criação de item aceita `attributes:[{"attributeId":1,"value":false}]`; as atribuições são atômicas com a criação. O detalhe do item inclui atributos, enquanto a listagem permanece leve. O PUT do item preserva as atribuições.

Filtre itens com parâmetros `attributeFilter` repetidos no formato `id:operador:valor`, por exemplo `attributeFilter=12:gte:0.25&attributeFilter=13:eq:false`. Os filtros são combinados com AND antes da paginação. TEXT aceita `eq` e `contains` sem distinção de caixa; INTEGER, DECIMAL, DATE e DATETIME aceitam `eq`, `gt`, `gte`, `lt`, `lte`; BOOLEAN e SELECT aceitam `eq`; MULTI_SELECT aceita `contains` com ID de opção. Datas e datas com hora local usam formato ISO. Os valores são armazenados em colunas tipadas e relações de seleção, sem JSON no banco.

O serviço valida o tipo dos valores e a cardinalidade das seleções; essas regras não são totalmente garantidas contra gravações SQL diretas. PostgreSQL e todas as combinações de operações concorrentes ainda não foram validados. A limitação existente de integridade de fabricantes permanece documentada no ADR 002.
