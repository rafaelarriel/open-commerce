# Contatos pertencentes ao parceiro e enums aninhados

Status: aceita para este marco.

Enums específicos de entidades ficam aninhados e são persistidos pelo nome. Contact é um módulo independente com repositório e serviço internos, expostos por ContactApi. Partner guarda uma chave estrangeira opcional e única para Contact e chama a API na mesma transação. PUT substitui a representação completa: contato omitido, nulo ou vazio remove a associação e o registro pertencente ao parceiro. A desativação o preserva. Não há compartilhamento de contato nem implementação de User. A migração inicial cria o esquema porque não existe migração anterior de Partner neste repositório. Migrações futuras devem preservar o histórico Flyway e migrar os dados existentes.
