# Fundamentos do frontend

[English](FRONTEND.md)

O cliente React/Vite utiliza o tema compacto Graphite & Indigo. As cores são variáveis CSS semânticas em `frontend/src/style.css`, incluindo superfícies claras e escuras, cor primária, bordas e cores de estado. Inter e Geist Mono são distribuídas localmente; as licenças das fontes estão em `frontend/public/licenses`. Lucide é a biblioteca geral de ícones. O SVG de quatro quadrados e o componente Brand representam o OpenCommerce.

A estrutura possui cabeçalho global, navegação de módulos, menu lateral contextual, área de trabalho e estado real do backend. A navegação é configurada centralmente em `src/app/navigation.ts`; a rota determina o módulo e a seção selecionados. A preferência do menu lateral, o idioma e o tema são armazenados localmente. O tema de sistema acompanha a preferência do sistema operacional. O roteamento por hash suporta arquivos locais e preserva o histórico do navegador; links diretos usam endereços como `#/catalog/items`. Os destinos de Parceiros e Catálogo exibem páginas em desenvolvimento, sem telas comerciais funcionais. Não os apresente como CRUD concluído.

As traduções em inglês e português brasileiro ficam em `src/locales`. Use traduções nos textos visíveis. Os utilitários de data e número recebem uma localidade; a moeda deve ser informada separadamente e não é deduzida do idioma. Os tokens de tema e indicadores de foco se aplicam à interface.

O TanStack Query gerencia a consulta periódica de saúde e as novas tentativas. `src/backend.ts` é a fronteira da verificação: usa a ponte restrita de preload quando disponível; caso contrário, usa `VITE_BACKEND_URL` (por padrão, o backend local). Uma resposta bem-sucedida deve conter `status: OK`. O projeto ainda não implementa o processo principal nem o preload do Electron; inicialização e empacotamento desktop não foram validados. Nunca exponha Node ou credenciais ao renderizador.

A base inclui configuração Tailwind compatível com shadcn, botão, estados reutilizáveis, diálogo de confirmação e tabela com TanStack Table. React Hook Form e Zod estão instalados para formulários futuros; nenhum fluxo de formulário foi implementado ainda. Adicione somente componentes necessários. Nas próximas telas, use rotas dedicadas para visualizar/criar/editar entidades complexas, componentes de leitura na visualização, painéis laterais para formulários contextuais curtos, diálogos grandes para seleções contextuais e confirmações para ações relevantes. Colunas específicas, paginação no servidor, filtros e ações pertencem à funcionalidade, não a um framework genérico de CRUD. A tabela atual é uma base de renderização e ainda não implementa esses controles.

Na raiz, execute `npm run dev:frontend`, `npm run test`, `npm run lint` e `npm run build`. Configure `VITE_BACKEND_URL` para outro backend no navegador. O comando de lint do frontend atualmente verifica TypeScript; não é um conjunto de regras ESLint.
