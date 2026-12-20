# Integridade de fabricantes do catálogo — pendente

Status: adiada como limitação conhecida de integridade de negócio no Catalog Core.

A mesma limitação se aplica a ItemSupplier: desativação posterior do Partner ou remoção de SUPPLIER pode deixar a relação comercialmente inválida. Novas associações, reativações e seleção como preferido exigem parceiro elegível; relações históricas são mantidas.

Um item deve referenciar um parceiro com o papel MANUFACTURER. Uma chave estrangeira para partners, sozinha, não garante esse papel. Validar ao criar o item não é suficiente, pois uma atualização posterior ou concorrente de Partner pode removê-lo. Catalog não pode acessar a implementação interna de Partner, e Partner não deve depender de Catalog; portanto, uma verificação apenas na aplicação também precisaria de um protocolo compartilhado seguro para concorrência.

Novas atribuições e alterações de fabricante são verificadas via PartnerApi para exigir fabricante ativo. Referências existentes são preservadas quando o parceiro é desativado. A remoção do papel MANUFACTURER de um parceiro referenciado não é impedida; alterações concorrentes também podem invalidar uma atribuição. Avaliar uma restrição de banco para a chave `(partner_id, kind)` de `partner_kinds`, considerando as atualizações da coleção pelo Hibernate e transações concorrentes em H2 e PostgreSQL. Outra opção é um protocolo de bloqueio compartilhado com contrato público restrito.
