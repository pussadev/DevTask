# DevTask — Arquitetura de Software

Projeto Integrador · ADS · 2º período · Ciclo 3 · 2026

Autor: Murilo Pussa de Lima Filho. Base técnica: main `bf64500`. Auditoria e medições: 30/11/2026.

## 1. Contexto e estilo arquitetural

O DevTask é uma plataforma para estudantes de programação organizarem metas, tarefas, prioridades, tecnologias e progresso. O backend é um monólito organizado em camadas e responsabilidades funcionais, com uma SPA React desacoplada por API REST/JSON. A modularidade é organizacional: não há isolamento formal de módulos nem microsserviços.

A escolha privilegia a simplicidade de desenvolvimento individual, implantação local e manutenção. Controllers recebem requisições e DTOs; services concentram regras de negócio; repositories acessam o banco via JPA; entidades representam o domínio. Configurações, segurança e tratamento de exceções são responsabilidades transversais. A interface `ConsultaEstruturada<T>` e a classe abstrata `ConsultaEstruturadaService<T>` permitem reutilizar o fluxo de consulta e especializar a ordenação de metas e tarefas.

## 2. Diagramas C4

### Nível 1 — Contexto

![Contexto](diagramas/c4-contexto.svg)

O estudante interage com o DevTask para organizar seus estudos e consultar o progresso.

### Nível 2 — Containers

![Containers](diagramas/c4-containers.svg)

Container no C4 significa unidade de execução ou armazenamento, não necessariamente container Docker. O frontend roda fora do Docker. O Compose executa SQL Server, inicializador db-init (temporário) e backend. O inicializador aguarda o banco saudável, aplica scripts e permissões e termina antes do backend. O banco usa volume persistente e não publica porta no host. Swagger integra a API, não é um sistema externo.

A SPA utiliza a API pelo endereço local `http://localhost:8081/api`; o backend comunica-se com o SQL Server pela rede interna do Compose. A API exige JWT nas operações protegidas e restringe o acesso aos recursos do usuário autenticado.

### Nível 3 — Componentes da API

![Componentes](diagramas/c4-componentes.svg)

Visão lógica agrupada por responsabilidade, não um diagrama exaustivo de chamadas entre classes. DTOs e entidades são tipos compartilhados entre as camadas; configurações e tratamento de exceções são transversais. Os arquivos DOT estão no mesmo diretório dos SVGs, permitindo edição e regeneração.

## 3. Decisões arquiteturais e trade-offs

| Decisão | Benefício e justificativa | Custo ou limitação |
|---|---|---|
| Monólito em camadas | Desenvolvimento individual, responsabilidades separadas, implantação simples | Escala do backend como unidade; falha pode afetar toda a API |
| REST/JSON + SPA React | Separação de interface e regras; contrato documentado com OpenAPI | Latência de rede, contrato e CORS |
| JWT stateless | Sem sessão no servidor; autenticação das rotas protegidas | Expiração de 60 min; logout local não revoga token |
| SQL Server + JPA | Integridade relacional, trigger de progresso, índice de tarefas | Dependência do SGBD e pool de 10 conexões |
| Docker Compose | Ambiente local reproduzível e volume persistente | Host único, sem redundância; frontend externo |
| TanStack Query | Cache por usuário e invalidação após mutações | Gestão de consistência, carregamento e erros |
| Lazy loading de rotas | Carregamento sob demanda dos módulos de interface | Espera na primeira navegação e necessidade de feedback |
| Algoritmos Java em memória | Demonstração acadêmica de fila, busca e ordenação | Custo cresce com volume; fila reconstruída e sem garantia de consumo atômico entre clientes |
| Trigger de progresso | Atualização do progresso da meta após alterações de tarefas no banco | Regra distribuída entre aplicação e banco, exigindo testes de integração |

### 3.1 Stack tecnológica

- Backend: Java 21, Spring Boot 4.2.0, Spring Data JPA, Spring Security, JJWT 0.13.0, Springdoc 3.2.1 e Maven.
- Banco: SQL Server 2025 Express, constraints, chaves estrangeiras, função `fn_progresso`, trigger `tr_progresso`, procedure `sp_relatorio` e índice `IX_Tarefa_Meta_Status`.
- Frontend: React 19, TypeScript 6, Vite 8, Tailwind 4, Axios, TanStack Query 5, React Router 7, Zod e React Hook Form.
- Infraestrutura e validação: Docker Compose, JUnit, JaCoCo 0.8.13 e Grafana k6.

## 4. Atributos de qualidade e evidências

| Atributo | Meta | Resultado observado | Avaliação |
|---|---|---|---|
| Escalabilidade | 100 usuários simultâneos | 100 VUs por 60 s; 23.556 requisições no cenário final; 0 falhas | Atingida no cenário local de leitura |
| Desempenho | p95 ≤ 500 ms nas consultas comuns | p95 de 13,35 ms com 100 VUs | Atingida no cenário testado |
| Disponibilidade | 99,5% mensal após implantação | Recuperação observada em 9,72 s após reinício do backend; IDs das 4 metas preservados | Recuperação aprovada; meta mensal não medida |
| Manutenibilidade | 70% de cobertura de linhas das regras críticas | 97,03% nas regras críticas; 91,55% no backend; 203 testes aprovados | Meta de cobertura atingida |

Os cinco cenários k6 somaram 33.696 requisições sem falhas. A carga foi aplicada a quatro consultas GET autenticadas, com uma única conta, dados reduzidos e rede interna do Docker. Não equivale a cem contas distintas nem comprova desempenho em produção. A cobertura mede execução de linhas, não ausência de defeitos ou todos os caminhos possíveis.

Metodologia, dados detalhados, limites e arquivos de evidência: [METRICAS.md](METRICAS.md).

## 5. Autoanálise arquitetural

**Por que não microsserviços?** Um desenvolvedor, escopo acadêmico e implantação local não justificam o custo de orquestração, observabilidade distribuída e consistência entre serviços. Os testes locais atendem à carga planejada de leitura, sem evidência de necessidade de distribuição do backend.

**Onde surgiriam gargalos?** Pool HikariCP de 10 conexões, consultas sem paginação, crescimento dos dados e algoritmos em memória. Bubble Sort tem pior caso quadrático; a busca binária exige dados ordenados e seu endpoint inclui a preparação dos dados. A fila reconstruída por requisição não garante consumo atômico entre clientes. Medir cargas maiores e operações de escrita antes de otimizar.

**O que acontece se o banco falhar?** Operações dependentes do banco podem ficar indisponíveis. Tratamento de erros, políticas de reinício e volume persistente não equivalem a alta disponibilidade ou backup. O teste controlado reiniciou somente o backend e confirmou a recuperação da consulta autenticada, não a recuperação de uma falha do banco.

**A arquitetura favorece manutenção?** Sim, pela separação em camadas, contratos, interfaces, abstrações e testes. A execução instrumentada aprovou 203 testes em 16 classes de teste; 588 de 606 linhas das regras críticas foram cobertas. Permanecem 18 linhas críticas não cobertas e não há medição de cobertura do frontend.

**Como a arquitetura favorece a IHM?** TanStack Query permite representar estados de carregamento, atualização e erro, além de invalidar consultas após mutações de metas e tarefas. Lazy loading utiliza feedback de espera; formulários apresentam validação e operações destrutivas pedem confirmação. Essas escolhas favorecem visibilidade do estado e prevenção de erros. Avaliação real com usuários e iteração permanecem pendentes.

## 6. Evolução e riscos

| Prioridade sugerida | Evolução | Justificativa |
|---|---|---|
| Alta antes de publicação | HTTPS, gestão de segredos, revisão de segurança e configuração | Reduzir riscos de exposição e autenticação |
| Alta antes de publicação | Monitoramento de disponibilidade, logs e métricas; backup com teste de restauração | Avaliar a meta mensal e recuperar dados |
| Alta se houver uso concorrente de escrita | Consumo atômico da fila e testes concorrentes | Evitar processamento duplicado |
| Conforme crescimento | Paginação e análise de consultas, pool e algoritmos | Controlar latência e consumo de recursos |
| Próxima evolução de qualidade | Testes automatizados do frontend e cobertura de branches do backend | Ampliar a evidência de qualidade |
| Próxima etapa acadêmica | Teste real de usabilidade e iteração | Validar a experiência com estudantes |

## 7. Conclusão

O monólito em camadas com SPA desacoplada é coerente com o contexto atual do DevTask. Três metas quantitativas foram atingidas no escopo avaliado, e a recuperação local foi demonstrada. A arquitetura atende ao escopo técnico planejado, mas os resultados não constituem certificação de prontidão para produção, alta disponibilidade ou usabilidade real.
