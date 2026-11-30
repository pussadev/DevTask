# DevTask

Plataforma web para gerenciamento de estudos em programação.

## Sobre o projeto

O DevTask tem como objetivo auxiliar estudantes de tecnologia
na organização de metas, tarefas, prioridades e prazos,
permitindo o acompanhamento da evolução do aprendizado.

## Funcionalidades implementadas no backend

- Cadastro e autenticação JWT de usuários.
- Gerenciamento de metas e tarefas, prioridades e prazos.
- Organização por tecnologias e categorias (catálogos somente para consulta na API).
- Progresso automático das metas pelo SQL Server.
- Fila FIFO de estudos, busca linear e binária, Bubble Sort e Merge Sort.
- Documentação interativa Swagger e execução com Docker Compose.

## Funcionalidades planejadas

- Interface web e dashboard de acompanhamento.
- Relatórios de desempenho (procedure SQL existente, sem endpoint de relatório).

## Tecnologias

### Backend
- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Spring Security
- JWT
- Springdoc OpenAPI 3.2.1
- Maven, JUnit e MockMvc
- Docker Compose

### Frontend (planejado)
- React
- TypeScript
- Tailwind CSS

### Banco de dados
- Microsoft SQL Server

## Arquitetura

Monólito modular com arquitetura em camadas e API REST.

## Desenvolvedor

Murilo Pussa de Lima Filho

## Status

Backend validado no escopo acadêmico em 30/11/2026: 203 testes aprovados em 16 classes, sem falhas, erros ou ignorados. São 31 operações REST documentadas, sendo 25 disponíveis (2 públicas e 23 autenticadas) e 6 bloqueadas. Frontend e versionamento final da sprint pendentes.

## Execução rápida

Com Docker Desktop/Compose em execução, configure `.env.docker` na raiz conforme [guia Docker](docs/DOCKER.md) e execute:

```powershell
docker compose --env-file .env.docker up -d --build
docker compose --env-file .env.docker ps -a
```

Aguarde o banco saudável, o inicializador terminar com código 0 e o backend iniciar. Swagger: http://localhost:8081/swagger-ui.html. Para execução nativa (porta 8080), consulte o README do backend. Não use `down -v` para uma parada normal, pois remove o volume de dados.

## Documentação

- [Backend e configuração local](backend/README.md)
- [Contrato REST](backend/API.md)
- [Testes](backend/TESTES.md)
- [Estruturas de dados](backend/ESTRUTURA_DE_DADOS.md)
- [Programação orientada a objetos](backend/POO.md)
- [Docker Compose](docs/DOCKER.md)
- [Banco de dados](database/README.md)

A aprovação dos testes não representa cobertura integral do código. A configuração é acadêmica/local, não de produção.
