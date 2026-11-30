# DevTask — Interação Humano-Máquina (IHM)

**Projeto Integrador — Análise e Desenvolvimento de Sistemas, 2º período**
**Autor:** Murilo Pussa de Lima Filho
**Data da avaliação:** 30/11/2026
**Disciplina:** Arquitetura de Software e IHM

## 1. Objetivo e protótipo navegável

O DevTask auxilia estudantes de programação na organização de objetivos, tarefas e progresso de estudos. O próprio frontend funcional em React, TypeScript, Vite e Tailwind CSS foi adotado como protótipo navegável de alta fidelidade, integrado à API Spring Boot e ao SQL Server. A aceitação dessa alternativa ao Figma deve ser confirmada com a docente, se necessário.

| Interface | Rota | Finalidade |
|---|---|---|
| Login | `/login` | Autenticação |
| Cadastro | `/cadastro` | Criação de conta |
| Dashboard | `/dashboard` | Indicadores e progresso |
| Minhas metas | `/metas` | Gerenciamento de objetivos |
| Tarefas | `/tarefas` | Organização de atividades |
| Fila de estudos | `/fila` | Consulta e conclusão em ordem FIFO |
| Busca e ordenação | `/busca` | Busca linear e binária; Bubble Sort e Merge Sort |
| Meu perfil | `/perfil` | Dados da conta e indicadores |
| Ajuda (iteração) | `/ajuda` | Orientações e perguntas frequentes |

A interface utiliza tema escuro, componentes reutilizáveis, menu responsivo, estados de carregamento e erro, notificações, validação de formulários e confirmação de exclusões. Inclui navegação por teclado, indicadores de foco, link para pular ao conteúdo principal e respeito à preferência por movimento reduzido. Esses recursos não equivalem a uma certificação de acessibilidade.

## 2. Avaliação heurística de Nielsen

A avaliação técnica inicial foi qualitativa, baseada nas funcionalidades implementadas. Não corresponde a uma inspeção independente nem a uma pontuação padronizada de usabilidade.

| Heurística | Exemplo específico | Avaliação inicial |
|---|---|---|
| 1. Visibilidade do estado do sistema | Indicadores de carregamento, notificações e barras de progresso | Atendida |
| 2. Correspondência com o mundo real | Metas, tarefas, prazos e prioridades | Atendida |
| 3. Controle e liberdade | Cancelamento de modais e confirmação de exclusões; sem desfazer exclusão | Parcial |
| 4. Consistência e padrões | Componentes, cores e navegação reutilizados | Atendida |
| 5. Prevenção de erros | Validação de campos com Zod e confirmação de operações destrutivas | Atendida |
| 6. Reconhecimento em vez de memorização | Menu, filtros e identificadores disponíveis nas telas de busca | Atendida |
| 7. Flexibilidade e eficiência | Busca, filtros e conclusão rápida; sem atalhos específicos de produtividade | Parcial |
| 8. Design estético e minimalista | Hierarquia visual, cartões e indicadores organizados | Atendida |
| 9. Reconhecimento e recuperação de erros | Mensagens de validação, feedback de falhas e nova tentativa em consultas | Atendida |
| 10. Ajuda e documentação | Explicações de algoritmos e fila, inicialmente sem página dedicada | Parcial |

Resultado inicial: sete heurísticas classificadas como atendidas e três como parcialmente atendidas. A iteração acrescentou uma página de Ajuda, fortalecendo a heurística 10. A classificação não constitui comprovação integral de conformidade.

## 3. Relação entre arquitetura e IHM

| Decisão técnica | Manifestação na interface |
|---|---|
| TanStack Query, cache por usuário e invalidação após mutações | Reutilização de dados e atualização das listas e indicadores |
| Requisições assíncronas | Estados de carregamento, atualização, erro e nova tentativa |
| React.lazy e Suspense | Carregamento de páginas sob demanda e feedback durante a espera |
| React Hook Form e Zod | Validação de entradas e mensagens próximas aos campos |
| Spring Security e JWT | Rotas privadas e controle de sessão |
| Spring Boot e tratamento global de exceções | Respostas de erro estruturadas para apresentação ao usuário |
| Trigger de progresso no SQL Server | Atualização do progresso das metas conforme as tarefas concluídas |
| Componentes React e Tailwind CSS | Consistência visual e adaptação a diferentes telas |

Os benefícios descritos decorrem do desenho da solução; não foram isoladamente quantificados em testes de experiência. Consulte [Arquitetura](ARQUITETURA.md) e [Métricas](METRICAS.md) para os resultados técnicos do backend.

## 4. Avaliação exploratória com usuários

Foram relatados testes com dois participantes externos, seguidos de autoavaliação do desenvolvedor em dispositivo físico. A amostra é pequena e não representativa. O roteiro planejado previa oito atividades por participante, preferencialmente sem orientação sobre onde clicar, com registro de sucesso independente, conclusão assistida, falha, tempo, erros e satisfação. As fichas individuais não foram preenchidas ou disponibilizadas; portanto, não se afirma que todas as tentativas planejadas foram observadas individualmente.

| ID | Atividade planejada | Critério de sucesso |
|---|---|---|
| T01 | Criar conta | Cadastro concluído |
| T02 | Entrar na conta | Dashboard acessado |
| T03 | Criar meta Aprender Java, prioridade alta | Meta cadastrada |
| T04 | Criar tarefa Estudar POO vinculada à meta | Tarefa cadastrada |
| T05 | Concluir tarefa | Status atualizado |
| T06 | Consultar progresso | Percentual correto identificado |
| T07 | Buscar Estudar POO | Resultado localizado |
| T08 | Sair da conta | Retorno ao login |

Meta planejada: pelo menos 90% de sucesso independente e satisfação média de pelo menos 4/5. A taxa seria calculada dividindo os sucessos sem ajuda pelo número de tentativas efetivamente avaliadas, excluindo atividades não avaliadas. A autoavaliação do desenvolvedor seria separada da métrica externa.

| Indicador | Resultado registrado |
|---|---|
| Participantes externos | 2 |
| Resultado geral externo | Aprovado conforme relato do desenvolvedor |
| Dificuldades ou sugestões externas | Nenhuma relatada |
| Tentativas individuais e ajuda | Não registradas |
| Tempo, erros e notas de satisfação | Não registrados |
| Taxa de sucesso independente | Não calculável |
| Atingimento das metas de usabilidade | Não demonstrado quantitativamente |

### 4.1. Ambiente e incidente de configuração

Os celulares acessaram o frontend pela rede local, utilizando configuração temporária do Vite com proxy para o backend Docker em loopback. O cadastro inicialmente retornou erro de permissão. O diagnóstico com requisições vazias ao endpoint `/api/usuarios` retornou HTTP 400 para a origem `http://localhost:3000` e HTTP 403 com `Invalid CORS request` para a origem de rede local testada. O proxy temporário foi ajustado para encaminhar a origem autorizada e o acesso foi confirmado pelo desenvolvedor. Não houve alteração permanente do backend ou do Docker. A configuração é exclusiva do laboratório doméstico confiável, utiliza HTTP e não é indicada para produção. Deve ser removida antes do versionamento.

## 5. Autoavaliação de compatibilidade — iPhone 16 Pro / Safari

Resultado informado pelo desenvolvedor em 30/11/2026. Todos os itens abaixo foram aprovados no dispositivo físico.

| Grupo | Critério | Resultado |
|---|---|---|
| Interface | Login sem elementos cortados | Aprovado |
| Interface | Ausência de rolagem horizontal | Aprovado |
| Interface | Abertura e fechamento do menu lateral | Aprovado |
| Interface | Dashboard e gráficos proporcionais | Aprovado |
| Interface | Modais totalmente visíveis | Aprovado |
| Interface | Teclado virtual não impede preenchimento | Aprovado |
| Interface | Campos sem zoom automático indesejado | Aprovado |
| Funcional | Cadastro | Aprovado |
| Funcional | Login e autenticação | Aprovado |
| Funcional | Criação de meta | Aprovado |
| Funcional | Criação de tarefa | Aprovado |
| Funcional | Edição de tarefa | Aprovado |
| Funcional | Conclusão de tarefa | Aprovado |
| Funcional | Atualização de progresso | Aprovado |
| Funcional | Fila FIFO | Aprovado |
| Funcional | Busca linear e binária | Aprovado |
| Funcional | Bubble Sort e Merge Sort | Aprovado |
| Funcional | Perfil | Aprovado |
| Funcional | Logout | Aprovado |
| Safari | Sessão mantida ao atualizar página | Aprovado |
| Safari | Resposta dos botões ao toque | Aprovado |
| Safari | Seleção de datas | Aprovado |
| Safari | Notificações | Aprovado |
| Safari | Navegação em paisagem | Aprovado |
| Safari | Retorno após minimizar navegador | Aprovado |

Total: 25/25 (100% dos critérios avaliados). Interface: 7/7; funcionalidades: 12/12; Safari: 6/6. Não generalizar para outras versões de iOS, navegadores ou para a taxa de sucesso de usuários externos.

## 6. Iteração da interface

A avaliação heurística identificou ausência de uma central de ajuda. Os participantes externos não solicitaram alterações. A melhoria foi escolhida pelo desenvolvedor com apoio da análise heurística, após a avaliação inicial, e não como resposta a uma dificuldade relatada por um participante.

Foi criada a página `/ajuda`, com primeiros passos, orientações sobre metas e tarefas, progresso, fila FIFO, algoritmos, perguntas frequentes e segurança. A navegação lateral e o roteamento protegido foram atualizados, mantendo o carregamento sob demanda. Arquivos alterados:

- `frontend/src/pages/ajuda/AjudaPage.tsx` (novo);
- `frontend/src/layouts/AppLayout.tsx`;
- `frontend/src/routes/AppRoutes.tsx`.

Não foram necessárias novas dependências nem alterações no backend ou banco de dados.

### 6.1. Reavaliação funcional pelo desenvolvedor

| Critério | Resultado |
|---|---|
| Opção Ajuda disponível no menu | Aprovado |
| Página carrega normalmente | Aprovado |
| Links dos primeiros passos funcionam | Aprovado |
| Explicações dos algoritmos aparecem | Aprovado |
| Perguntas frequentes abrem e fecham | Aprovado |
| Orientações de segurança são exibidas | Aprovado |
| Responsividade no computador | Aprovado |
| Responsividade no iPhone | Aprovado |
| Demais páginas continuam funcionando | Aprovado |
| Menu lateral fecha ao selecionar Ajuda no celular | Aprovado |

Resultado: 10/10 critérios aprovados. Os dois participantes externos não reavaliaram a nova página. Assim, há evidência de evolução heurística e validação funcional interna, mas não de reavaliação externa da melhoria nem de ganho de usabilidade medido. Para complementar o critério acadêmico de iteração com usuários, recomenda-se solicitar aos participantes que localizem a Ajuda sem instruções e avaliem a clareza e utilidade das orientações, registrando respostas reais.

### 6.2. Validação técnica

Build Vite 8.4.0 concluído em 872 ms, código de saída 0. ESLint concluído com código 0.

| Indicador | Build anterior | Build após melhoria |
|---|---:|---:|
| Módulos transformados | 3.043 | 3.044 |
| JavaScript principal (kB) | 394,75 | 395,30 |
| JavaScript principal gzip (kB) | 126,12 | 126,29 |
| CSS (kB) | 25,33 | 25,66 |
| CSS gzip (kB) | 5,77 | 5,81 |
| Chunk Ajuda (kB) | — | 6,49 |
| Chunk Ajuda gzip (kB) | — | 2,18 |

O aumento do JavaScript principal foi de aproximadamente 0,14% (0,55 kB). O chunk separado da Ajuda é compatível com a estratégia de carregamento sob demanda. Esses valores medem tamanho de artefatos compilados, não latência percebida nem tempo de carregamento em dispositivos reais.

## 7. Autoanálise e próximos passos

A interface apresenta recursos de feedback, consistência, prevenção de erros e responsividade conectados às decisões reais de arquitetura. A página de Ajuda amplia a orientação disponível ao estudante sem introduzir novos serviços. Permanecem oportunidades de recuperação de exclusões, atalhos de produtividade, testes de acessibilidade mais abrangentes e avaliação com amostra maior. A recuperação de registros foi adiada por exigir alterações de persistência e regras de negócio.

A principal limitação acadêmica é a ausência de registros individuais da avaliação externa e de reavaliação externa da melhoria. Os resultados de 100% são exclusivamente dos checklists internos de compatibilidade e validação funcional, não uma taxa de sucesso de usuários reais. Não foram disponibilizadas capturas de tela ou fichas individuais para anexar a este documento. Nenhuma métrica ausente foi estimada ou inventada.

## Referência conceitual

NIELSEN, Jakob. *10 Usability Heuristics for User Interface Design*. Nielsen Norman Group. https://www.nngroup.com/articles/ten-usability-heuristics/ (referência conceitual; não consultada online durante esta consolidação).
