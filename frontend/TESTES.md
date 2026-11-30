# DevTask — Validação do frontend

Data da validação: 30/11/2026. Escopo: integração local da SPA com backend e SQL Server em Docker Compose.

## Evidências técnicas

| Verificação | Resultado observado |
| --- | --- |
| SQL Server | Healthy |
| Inicializador do banco | Exited (0) |
| Backend | Running, porta 8081 publicada em loopback |
| GET /v3/api-docs | HTTP 200 |
| GET /api/metas sem token | HTTP 401 |
| npm run build | Código 0; 777 ms; 3043 módulos |
| npm run lint | Código 0 |
| npm audit | 0 vulnerabilidades reportadas |
| Git ignore | .env.docker, frontend/.env.local, node_modules e dist ignorados |
| Favicon | Presente em public e dist na validação anterior |

Tamanhos do build integrado: chunk principal 394,75 kB (126,11 kB gzip), dashboard 370,70 kB (107,48 kB gzip), CSS 27,02 kB (6,03 kB gzip). São medidas de build local, não latência de navegação nem cobertura de testes.

## Regressão manual

O desenvolvedor confirmou genericamente que os testes estavam corretos após receber o roteiro final. Não foi fornecido um relatório individual por caso, captura de cada tela ou log de execução de todos os passos. Portanto, a regressão é registrada como aprovada por confirmação geral, não como uma contagem verificada de testes independentes.

| Grupo | Roteiro e resultado esperado |
| --- | --- |
| Autenticação | Login válido e inválido, cadastro, duplicidade de e-mail, F5, logout e proteção de rotas |
| Dashboard | Contagens, tempo, percentual de conclusão e cores coerentes com as tarefas |
| Metas | Cadastro, consulta, edição, filtros, cancelamento e confirmação de exclusão |
| Tarefas | Cadastro, edição, filtros, conclusão, exclusão e atualização de progresso |
| Fila FIFO | Ordem de criação, exclusão de concluídas, próxima tarefa e avanço da fila |
| Busca linear | Título completo/parcial, caixa indiferente, ausência de resultados e validação |
| Busca binária | ID existente, inexistente e entradas inválidas |
| Bubble Sort | Prazo crescente, incluindo tarefas concluídas |
| Merge Sort | Prioridade decrescente, prazo crescente e ID como desempate |
| Integridade | Exclusão em cascata de tarefas ao remover meta de teste |
| Perfil | Dados da conta, indicadores, atualização e logout |
| Isolamento | Segunda conta sem acesso aos registros da primeira pela interface |
| Responsividade | Login, cadastro e seis páginas autenticadas em 390x844, 768x1024 e 1920x1080 |
| Acessibilidade | Teclado, Escape, menu mobile, modais, favicon, ausência de overflow indesejado |

Para reproduzir, use uma conta de teste e registros descartáveis. A fila pode concluir tarefas antigas; preserve os dados de demonstração. Teste a versão compilada com `npm.cmd run build` e `npm.cmd run preview` após liberar a porta 3000.

## Testes do backend

A execução anterior registrou 203 testes automatizados aprovados em 16 classes, sem falhas, erros ou ignorados. Consulte [backend/TESTES.md](../backend/TESTES.md). Esses testes não foram reexecutados na auditoria final do frontend.

## Limitações das evidências

- Não existe suíte automatizada de interface configurada nos scripts atuais.
- ESLint e TypeScript não substituem testes funcionais.
- A auditoria npm é pontual e não garante ausência de riscos de segurança.
- A proteção de um endpoint sem token e o isolamento visual não substituem uma auditoria completa de autorização.
- Não há relatório independente de conformidade de acessibilidade, teste de usabilidade com participantes externos ou benchmark de desempenho de produção nesta validação.
