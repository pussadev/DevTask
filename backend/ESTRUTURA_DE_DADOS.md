# DevTask — Estruturas de dados e algoritmos

## Objetivo
Aplicar estruturas de dados e algoritmos implementados em Java ao gerenciamento de metas e tarefas de estudo, além das operações CRUD persistidas no SQL Server.

## Implementações
| Classe | Aplicação | Melhor caso | Pior caso | Espaço auxiliar |
|---|---|---|---|---|
| Fila<T> | Inserir, consultar e remover tarefas FIFO | O(1) | O(1) | O(1) por operação |
| BuscaLinear | Busca por título | O(1) | O(n) | O(1) para primeiro resultado |
| BuscaBinaria | Busca por ID em lista ordenada | O(1) | O(log n) | O(1) na busca iterativa |
| BubbleSort | Ordenar tarefas por prazo e ID | O(n) | O(n²) | O(n) |
| MergeSort | Ordenar metas, IDs e ordem de criação | O(n log n) | O(n log n) | O(n) |

A fila usa nós encadeados; seu armazenamento total é O(n), e a conversão para lista custa O(n). A busca linear de todos os resultados percorre toda a lista e utiliza O(k) para k resultados. A busca binária pressupõe acesso aleatório e dados ordenados. Bubble Sort e Merge Sort preservam a lista original mediante cópia; ambos são estáveis. Merge Sort usa pilha recursiva O(log n).

## Integração REST
| Método | Rota | Regra |
|---|---|---|
| GET | /api/tarefas/fila | Tarefas não concluídas, por criação e ID |
| GET | /api/tarefas/fila/proxima | Primeiro elemento ou 404 |
| PATCH | /api/tarefas/fila/concluir | Concluir primeiro elemento ou 404 |
| GET | /api/tarefas/busca?titulo=texto | Busca linear parcial, sem distinção de maiúsculas |
| GET | /api/tarefas/busca-binaria/{id} | Busca por ID ou 404 |
| GET | /api/tarefas/ordenadas | Bubble Sort por prazo e ID |
| GET | /api/metas/ordenadas | Merge Sort por prioridade decrescente, prazo e ID |

Todas as rotas exigem JWT e restringem os dados ao usuário autenticado. Termo vazio ou ID não positivo gera 400.

## Fluxo FIFO
1. Recuperar tarefas do usuário.
2. Ordenar por data de criação e ID.
3. Enfileirar tarefas não concluídas.
4. Consultar ou remover o primeiro elemento.
5. Na conclusão, persistir o status CONCLUIDA pelo TarefaService.
6. A trigger do SQL Server recalcula o progresso da meta.

A fila é reconstruída a cada requisição; não é uma fila persistente independente nem um broker de mensagens. A montagem custa O(n log n) em memória, além da consulta ao banco. O endpoint binário também ordena antes da busca, portanto não tem custo total O(log n). Não há garantia de processamento exclusivo em requisições concorrentes.

## Evidências de validação — 30/11/2026
| Classe | Testes aprovados |
|---|---:|
| FilaTest | 12 |
| BuscaLinearTest | 15 |
| BuscaBinariaTest | 16 |
| BubbleSortTest | 16 |
| MergeSortTest | 17 |
| EstruturaDadosIntegrationTest | 18 |
| Total | 94 |

Todos aprovados na regressão de 203 testes. A conclusão de tarefa via fila também foi validada manualmente em Docker, com progresso de 100% preservado após recriação dos containers.

## Limitações
Não foram medidos tempos sob carga nem concorrência. O cadastro persiste tarefas via CRUD; a fila é uma representação derivada dos registros existentes. A aderência literal ao requisito acadêmico de cadastro com fila/struct deve ser confirmada com o professor.
