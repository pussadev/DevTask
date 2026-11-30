# DevTask

Plataforma web para gerenciamento de estudos em programação.

## Sobre o projeto

O DevTask auxilia estudantes de tecnologia a organizar metas, tarefas, prioridades e prazos e acompanhar a evolução do aprendizado. É um Projeto Integrador de Análise e Desenvolvimento de Sistemas (ADS).

## Funcionalidades implementadas

- Cadastro de usuários, autenticação JWT e rotas protegidas.
- Dashboard com indicadores, tempo de estudo e gráficos de progresso.
- CRUD de metas e tarefas, filtros, prioridades e prazos.
- Organização por categorias e tecnologias (catálogos somente para consulta na API).
- Progresso automático das metas pelo SQL Server.
- Fila FIFO de estudos, busca linear por título e busca binária por ID.
- Bubble Sort de tarefas por prazo e Merge Sort de metas por prioridade e prazo.
- Perfil com dados da conta, indicadores e encerramento da sessão.
- Interface responsiva em português, tema escuro e feedback de operações.
- Documentação Swagger e execução do backend e banco com Docker Compose.

## Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Frontend | React 19.3.1, TypeScript 6.0.3, Vite 8.4.0, Tailwind CSS 4.3.5 |
| Backend | Java 21, Spring Boot 4.2.0, Spring Data JPA, Spring Security, JWT, Maven |
| Banco de dados | Microsoft SQL Server 2025 Express |
| Documentação e testes | Springdoc OpenAPI 3.2.1, JUnit, MockMvc, ESLint |
| Infraestrutura local | Docker Compose |

## Arquitetura

Monólito modular no backend, com arquitetura em camadas e API REST. O frontend é uma SPA independente, organizada em componentes, páginas, hooks, serviços e contextos.

```mermaid
flowchart TD
    A[React SPA - localhost:3000] -->|REST JSON / JWT| B[Spring Boot - localhost:8081]
    subgraph Docker Compose
        B -->|JPA / JDBC| C[(SQL Server)]
        D[Inicializador do banco] --> C
    end
```

O frontend é executado fora dos containers. O SQL Server usa volume persistente e não tem porta publicada no host pela configuração Compose atual.

## Execução rápida

Pré-requisitos: Git, Docker Desktop com Compose, Node.js e npm compatíveis com o projeto. Ambiente frontend validado com Node.js 26.13.1 e npm 11.20.0.

Na raiz, configure `.env.docker` conforme o [guia Docker](docs/DOCKER.md). Em seguida:

```powershell
docker compose --env-file .env.docker up -d --build
docker compose --env-file .env.docker ps -a
```

Aguarde o SQL Server saudável, o inicializador terminar com código 0 e o backend iniciar. Em outro terminal, a partir da raiz:

```powershell
cd frontend
npm.cmd ci
Copy-Item .env.example .env.local
npm.cmd run dev
```

Copie o exemplo apenas se `.env.local` ainda não existir. A URL padrão é `VITE_API_URL=http://localhost:8081/api`.

- Interface: http://localhost:3000
- Swagger: http://localhost:8081/swagger-ui.html
- OpenAPI: http://localhost:8081/v3/api-docs

Cadastre uma conta na interface para começar. Para testar a versão compilada, encerre o servidor de desenvolvimento e execute `npm.cmd run build` e `npm.cmd run preview` na pasta frontend.

Para parar os containers, use `docker compose --env-file .env.docker down` na raiz. Não use `down -v` em uma parada normal: isso remove o volume de dados. Para execução nativa do backend (porta 8080), consulte seu README e ajuste a URL da API no frontend.

## Validação

Em 30/11/2026, o backend havia registrado 203 testes automatizados aprovados em 16 classes, sem falhas, erros ou ignorados. São 31 operações REST documentadas, sendo 25 disponíveis (2 públicas e 23 autenticadas) e 6 bloqueadas.

Na auditoria integrada do frontend: build e ESLint com código de saída 0, npm audit sem vulnerabilidades reportadas, Swagger HTTP 200 e consulta de metas sem autenticação HTTP 401. A regressão manual foi aprovada por confirmação geral do desenvolvedor, sem registro individual de cada verificação. Esses resultados não representam cobertura integral nem certificação de segurança.

## Limitações e evolução

- Configuração acadêmica/local, não preparada para implantação pública em produção.
- Perfil somente para consulta; não há edição de conta ou recuperação de senha implementadas.
- Relatórios avançados permanecem planejados (procedure SQL existente, sem endpoint de relatório).
- A fila é reconstruída a partir das tarefas; não há garantia de processamento exclusivo entre requisições simultâneas.
- O tempo exibido nas consultas inclui comunicação HTTP e processamento, não é um benchmark isolado dos algoritmos.

## Documentação

- [Frontend e execução](frontend/README.md)
- [Validação do frontend](frontend/TESTES.md)
- [Backend e configuração local](backend/README.md)
- [Contrato REST](backend/API.md)
- [Testes do backend](backend/TESTES.md)
- [Estruturas de dados](backend/ESTRUTURA_DE_DADOS.md)
- [Programação orientada a objetos](backend/POO.md)
- [Docker Compose](docs/DOCKER.md)
- [Banco de dados](database/README.md)

## Desenvolvedor

Murilo Pussa de Lima Filho
