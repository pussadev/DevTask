# DevTask — Execução com Docker Compose

## Pré-requisitos
Docker Engine com Compose; no Windows, Docker Desktop iniciado com WSL 2. A primeira execução requer acesso às imagens e dependências. Não exige instalação local de Java ou SQL Server para executar os containers.

## Arquitetura
```mermaid
flowchart LR
  U[Navegador localhost:8081] --> A[backend:8080]
  A --> S[sqlserver:1433]
  I[db-init] --> S
  S --> V[(sqlserver_data)]
```

| Serviço | Responsabilidade |
|---|---|
| sqlserver | SQL Server 2025 Express, healthcheck e volume persistente |
| db-init | Criar banco, executar scripts.sql e configurar permissões; termina com código 0 |
| backend | Spring Boot em Java 21, imagem multi-stage, usuário não root |

A porta do banco não é publicada no host. A API é publicada em 127.0.0.1:8081. O SQL Server local permanece separado.

## Credenciais
Na raiz, crie `.env.docker` a partir de `.env.example`, preenchendo `DEVTASK_DOCKER_SA_PASSWORD`, `DEVTASK_DOCKER_DB_PASSWORD` e `DEVTASK_DOCKER_JWT_SECRET`. Use senhas fortes distintas, preferencialmente alfanuméricas com prefixo `Aa1!` e sufixo hexadecimal aleatório, compatíveis com a substituição SQLCMD. O JWT exige 32 bytes aleatórios codificados em Base64. Não versione o arquivo nem publique suas credenciais. Mantenha as mesmas credenciais ao reutilizar o volume.

## Executar
Na raiz do repositório:
```powershell
docker compose --env-file .env.docker config --quiet
docker compose --env-file .env.docker up -d --build
docker compose --env-file .env.docker ps -a
docker compose --env-file .env.docker logs --tail 40 backend
```
Aguarde SQL Server healthy, db-init Exited (0) e a mensagem Started DevtaskApplication.

- Swagger: http://localhost:8081/swagger-ui.html
- OpenAPI: http://localhost:8081/v3/api-docs
- API: http://localhost:8081/api
- Frontend previsto: http://localhost:3000 (ainda não integrado ao Compose).

## Parar e reiniciar
```powershell
docker compose --env-file .env.docker down
docker compose --env-file .env.docker up -d
```
Não utilize `down -v` se quiser preservar os dados. Se db-init falhar, consulte seus logs; não apague o volume automaticamente. Uma inicialização parcial pode exigir intervenção.

## Evidências — 30/11/2026
- SQL Server healthy e db-init finalizado com código 0.
- Script original executado; progresso SQL 50% → 100% → 50% após rollback.
- Conexão JDBC, cadastro, login, meta, tarefa e conclusão pela fila validados.
- Progresso de 100% preservado após recriação dos containers.
- Swagger e consultas autenticadas validados após rebuild.

## Limitações
Compose acadêmico próprio, não comparado ao modelo original do professor. Configuração local com certificado SQL confiado sem validação de cadeia, documentação pública no host local, tags de imagem mutáveis e segredos por variáveis de ambiente. Não é uma configuração de produção. A regressão automatizada foi executada no banco local, não dentro do Compose. Não há frontend containerizado nesta etapa.
