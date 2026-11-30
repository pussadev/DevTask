# DevTask — Documentação da API REST

## 1. Informações gerais

A API REST do DevTask disponibiliza recursos para autenticação, gerenciamento de usuários, metas de estudo, tarefas, categorias e tecnologias.

- Versão do backend: 0.0.1-SNAPSHOT
- Protocolo local: HTTP
- Formato de comunicação: JSON
- Autenticação: JWT Bearer Token
- Codificação: UTF-8

### URL base

    http://localhost:8080/api

No Docker, a URL base é `http://localhost:8081/api`. O Swagger UI está em `/swagger-ui.html` e o JSON OpenAPI em `/v3/api-docs` (GET públicos).

Os exemplos de requisições e respostas apresentados neste documento são ilustrativos.

## 2. Autenticação

A API utiliza autenticação baseada em JSON Web Token (JWT).

Após realizar o login, o cliente recebe um token de acesso que deve ser enviado nas requisições protegidas.

### Cabeçalhos HTTP

    Content-Type: application/json
    Accept: application/json
    Authorization: Bearer SEU_TOKEN_JWT

### Características do token

| Propriedade | Valor |
|---|---|
| Algoritmo | HS256 |
| Tamanho da chave | 256 bits |
| Expiração | 3600 segundos |
| Emissor | devtask |
| Tipo | Bearer |
| Sessão | Stateless |

Quando o token expirar, o usuário deverá realizar um novo login.

A versão atual não possui refresh token nem endpoint de revogação de tokens.

## 3. Resumo dos endpoints

### Autenticação e usuários

| Método | Endpoint | Autenticação |
|---|---|---|
| POST | /api/auth/login | Pública |
| POST | /api/usuarios | Pública |
| GET | /api/usuarios/me | Obrigatória |

### Categorias

| Método | Endpoint | Acesso |
|---|---|---|
| GET | /api/categorias | Autenticado |
| GET | /api/categorias/{id} | Autenticado |
| POST | /api/categorias | Bloqueado |
| PUT | /api/categorias/{id} | Bloqueado |
| DELETE | /api/categorias/{id} | Bloqueado |

### Tecnologias

| Método | Endpoint | Acesso |
|---|---|---|
| GET | /api/tecnologias | Autenticado |
| GET | /api/tecnologias/{id} | Autenticado |
| POST | /api/tecnologias | Bloqueado |
| PUT | /api/tecnologias/{id} | Bloqueado |
| DELETE | /api/tecnologias/{id} | Bloqueado |

### Metas

| Método | Endpoint | Autenticação |
|---|---|---|
| POST | /api/metas | Obrigatória |
| GET | /api/metas | Obrigatória |
| GET | /api/metas/{id} | Obrigatória |
| PUT | /api/metas/{id} | Obrigatória |
| DELETE | /api/metas/{id} | Obrigatória |

### Tarefas

| Método | Endpoint | Autenticação |
|---|---|---|
| POST | /api/metas/{metaId}/tarefas | Obrigatória |
| GET | /api/metas/{metaId}/tarefas | Obrigatória |
| GET | /api/tarefas | Obrigatória |
| GET | /api/tarefas/{id} | Obrigatória |
| PUT | /api/tarefas/{id} | Obrigatória |
| DELETE | /api/tarefas/{id} | Obrigatória |

### Estruturas de dados

| Método | Endpoint | Autenticação |
|---|---|---|
| GET | /api/metas/ordenadas | Obrigatória |
| GET | /api/tarefas/ordenadas | Obrigatória |
| GET | /api/tarefas/busca?titulo=texto | Obrigatória |
| GET | /api/tarefas/busca-binaria/{id} | Obrigatória |
| GET | /api/tarefas/fila | Obrigatória |
| GET | /api/tarefas/fila/proxima | Obrigatória |
| PATCH | /api/tarefas/fila/concluir | Obrigatória |

### Quantidade de endpoints

| Recurso | Quantidade |
|---|---:|
| Autenticação | 1 |
| Usuários | 2 |
| Categorias | 5 |
| Tecnologias | 5 |
| Metas | 5 |
| Tarefas | 6 |
| Estruturas de dados | 7 |
| Total | 31 |

Existem 25 operações disponíveis (2 públicas e 23 autenticadas) e seis operações de escrita dos catálogos bloqueadas. O Swagger documenta todas as 31; a indicação JWT não concede acesso às operações bloqueadas.

## 4. Usuários

### 4.1. Cadastrar usuário

Método: POST

Endpoint: /api/usuarios

Autenticação: não obrigatória.

#### Requisição

```json
{
    "nome": "Estudante DevTask",
    "email": "estudante@example.test",
    "senha": "SenhaFicticia123!"
}
```

#### Validação dos campos

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| nome | String | Sim | Até 100 caracteres |
| email | String | Sim | E-mail válido, até 254 caracteres |
| senha | String | Sim | Entre 8 e 64 caracteres e até 72 bytes em UTF-8 |

#### Resposta — 201 Created

```json
{
    "id": 1030,
    "nome": "Estudante DevTask",
    "email": "estudante@example.test"
}
```

#### Possíveis erros

- 400: dados inválidos.
- 409: e-mail já cadastrado.

#### Regras de negócio

- O e-mail é normalizado para letras minúsculas.
- Não são permitidos e-mails duplicados.
- A senha é protegida com BCrypt de custo 12.
- A senha e seu hash não são retornados pela API.

### 4.2. Consultar perfil autenticado

Método: GET

Endpoint: /api/usuarios/me

Autenticação: obrigatória.

#### Resposta — 200 OK

```json
{
    "id": 1030,
    "nome": "Estudante DevTask",
    "email": "estudante@example.test"
}
```

#### Possíveis erros

- 401: token ausente, expirado ou inválido.

O usuário é identificado pelo token JWT, sem necessidade de informar seu ID na requisição.

## 5. Login

### 5.1. Autenticar usuário

Método: POST

Endpoint: /api/auth/login

Autenticação: não obrigatória.

#### Requisição

```json
{
    "email": "estudante@example.test",
    "senha": "SenhaFicticia123!"
}
```

#### Validação

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| email | String | Sim | E-mail válido, até 254 caracteres |
| senha | String | Sim | Até 64 caracteres |

#### Resposta — 200 OK

```json
{
    "token": "TOKEN_JWT_ILUSTRATIVO",
    "tipo": "Bearer",
    "expiresIn": 3600,
    "usuario": {
        "id": 1030,
        "nome": "Estudante DevTask",
        "email": "estudante@example.test"
    }
}
```

O campo expiresIn representa o tempo de validade do token em segundos.

#### Possíveis erros

- 400: dados inválidos.
- 401: e-mail ou senha inválidos.

A mensagem de credenciais inválidas não informa separadamente se o e-mail existe.

## 6. Categorias

As categorias representam áreas de estudo.

### 6.1. Listar categorias

Método: GET

Endpoint: /api/categorias

Autenticação: obrigatória.

#### Resposta — 200 OK

```json
[
    {
        "id": 1,
        "nome": "Backend"
    },
    {
        "id": 3,
        "nome": "Banco de dados"
    },
    {
        "id": 2,
        "nome": "Frontend"
    }
]
```

As categorias são retornadas em ordem alfabética.

### 6.2. Consultar categoria

Método: GET

Endpoint: /api/categorias/{id}

Exemplo: /api/categorias/1

#### Resposta — 200 OK

```json
{
    "id": 1,
    "nome": "Backend"
}
```

#### Possíveis erros

- 400: identificador com formato inválido.
- 401: autenticação inválida.
- 404: categoria não encontrada.

### 6.3. Operações de escrita

As operações abaixo estão implementadas, mas bloqueadas pela configuração atual de segurança:

- POST /api/categorias
- PUT /api/categorias/{id}
- DELETE /api/categorias/{id}

Para usuários autenticados, essas operações retornam 403 Forbidden.

O DTO de cadastro e atualização possui o campo nome, obrigatório, com até 80 caracteres.

A versão atual não possui um perfil administrativo autorizado a executar essas operações pela API.

## 7. Tecnologias

As tecnologias representam ferramentas, linguagens e conhecimentos associados às metas.

### 7.1. Listar tecnologias

Método: GET

Endpoint: /api/tecnologias

Autenticação: obrigatória.

#### Resposta — 200 OK

```json
[
    {
        "id": 1,
        "nome": "Java"
    },
    {
        "id": 2,
        "nome": "Spring Boot"
    },
    {
        "id": 3,
        "nome": "SQL Server"
    }
]
```

As tecnologias são retornadas em ordem alfabética.

### 7.2. Consultar tecnologia

Método: GET

Endpoint: /api/tecnologias/{id}

Exemplo: /api/tecnologias/1

#### Resposta — 200 OK

```json
{
    "id": 1,
    "nome": "Java"
}
```

#### Possíveis erros

- 400: identificador com formato inválido.
- 401: autenticação inválida.
- 404: tecnologia não encontrada.

### 7.3. Operações de escrita

As operações abaixo estão implementadas, mas bloqueadas:

- POST /api/tecnologias
- PUT /api/tecnologias/{id}
- DELETE /api/tecnologias/{id}

Para usuários autenticados, essas operações retornam 403 Forbidden.

O DTO de cadastro e atualização possui o campo nome, obrigatório, com até 80 caracteres.

## 8. Metas

As metas representam objetivos de aprendizagem pertencentes a um usuário.

Todas as operações exigem autenticação.

### 8.1. Cadastrar meta

Método: POST

Endpoint: /api/metas

#### Requisição

```json
{
    "titulo": "Desenvolver uma API REST",
    "categoriaId": 1,
    "prazo": "2027-01-30",
    "prioridade": 3,
    "tecnologiaIds": [1, 2, 3]
}
```

#### Validação dos campos

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| titulo | String | Sim | Até 120 caracteres |
| categoriaId | Integer | Sim | Inteiro positivo |
| prazo | LocalDate | Sim | Data no formato YYYY-MM-DD |
| prioridade | Short | Sim | Entre 1 e 3 |
| tecnologiaIds | Array de Integer | Sim | Identificadores positivos e não nulos |

O campo tecnologiaIds aceita uma lista vazia.

Identificadores repetidos de tecnologias são tratados pelo serviço para evitar associações duplicadas.

#### Resposta — 201 Created

```json
{
    "id": 10,
    "titulo": "Desenvolver uma API REST",
    "prazo": "2027-01-30",
    "prioridade": 3,
    "progresso": 0.00,
    "categoria": {
        "id": 1,
        "nome": "Backend"
    },
    "tecnologias": [
        {
            "id": 1,
            "nome": "Java"
        },
        {
            "id": 2,
            "nome": "Spring Boot"
        },
        {
            "id": 3,
            "nome": "SQL Server"
        }
    ]
}
```

#### Possíveis erros

- 400: dados inválidos.
- 401: autenticação inválida.
- 404: categoria ou tecnologia não encontrada.
- 409: conflito de integridade dos dados.

### 8.2. Listar metas

Método: GET

Endpoint: /api/metas

#### Resposta — 200 OK

```json
[
    {
        "id": 10,
        "titulo": "Desenvolver uma API REST",
        "prazo": "2027-01-30",
        "prioridade": 3,
        "progresso": 50.00,
        "categoria": {
            "id": 1,
            "nome": "Backend"
        },
        "tecnologias": [
            {
                "id": 1,
                "nome": "Java"
            }
        ]
    }
]
```

A listagem retorna exclusivamente as metas do usuário autenticado, ordenadas pelo prazo.

Caso não existam metas, a API retorna uma lista vazia.

### 8.3. Consultar meta

Método: GET

Endpoint: /api/metas/{id}

Exemplo: /api/metas/10

Resposta: 200 OK, contendo o objeto da meta.

Retorna 404 quando a meta não existe ou pertence a outro usuário.

### 8.4. Atualizar meta

Método: PUT

Endpoint: /api/metas/{id}

#### Requisição

```json
{
    "titulo": "Finalizar a API REST",
    "categoriaId": 1,
    "prazo": "2027-02-15",
    "prioridade": 2,
    "tecnologiaIds": [1, 2]
}
```

Resposta: 200 OK, contendo a meta atualizada.

A atualização utiliza o mesmo DTO e as mesmas validações do cadastro.

As associações com tecnologias são sincronizadas com a lista informada.

### 8.5. Excluir meta

Método: DELETE

Endpoint: /api/metas/{id}

Resposta: 204 No Content.

A exclusão remove a meta e seus registros dependentes, conforme as regras de exclusão em cascata do banco de dados.

Somente o proprietário da meta pode excluí-la.

### 8.6. Regras de negócio das metas

- O usuário proprietário é identificado pelo JWT.
- O cliente não deve enviar usuarioId.
- O progresso é calculado automaticamente.
- O progresso não pode ser definido diretamente pelo cliente.
- A prioridade deve estar entre 1 e 3.
- A categoria deve existir.
- As tecnologias informadas devem existir.
- Usuários não podem acessar metas de terceiros.
- Não existe validação específica que impeça prazos passados na versão atual.

## 9. Tarefas

As tarefas representam atividades necessárias para concluir uma meta.

Todas as operações exigem autenticação.

### 9.1. Cadastrar tarefa

Método: POST

Endpoint: /api/metas/{metaId}/tarefas

Exemplo: /api/metas/10/tarefas

#### Requisição

```json
{
    "titulo": "Implementar autenticação JWT",
    "prazo": "2027-01-10",
    "status": "PENDENTE",
    "minutos": 0
}
```

#### Validação dos campos

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| titulo | String | Sim | Até 120 caracteres |
| prazo | LocalDate | Sim | Formato YYYY-MM-DD |
| status | Enum | Sim | Status válido |
| minutos | Integer | Sim | Maior ou igual a zero |

#### Resposta — 201 Created

```json
{
    "id": 20,
    "metaId": 10,
    "titulo": "Implementar autenticação JWT",
    "prazo": "2027-01-10",
    "status": "PENDENTE",
    "minutos": 0,
    "criadaEm": "2026-11-28T21:00:00"
}
```

### 9.2. Listar tarefas de uma meta

Método: GET

Endpoint: /api/metas/{metaId}/tarefas

Resposta: 200 OK, contendo uma lista de tarefas.

As tarefas são ordenadas pelo prazo.

A meta deve pertencer ao usuário autenticado.

### 9.3. Listar tarefas do usuário

Método: GET

Endpoint: /api/tarefas

#### Resposta — 200 OK

```json
[
    {
        "id": 20,
        "metaId": 10,
        "titulo": "Implementar autenticação JWT",
        "prazo": "2027-01-10",
        "status": "PENDENTE",
        "minutos": 0,
        "criadaEm": "2026-11-28T21:00:00"
    }
]
```

A listagem inclui exclusivamente tarefas pertencentes às metas do usuário autenticado.

### 9.4. Consultar tarefa

Método: GET

Endpoint: /api/tarefas/{id}

Resposta: 200 OK, contendo o objeto da tarefa.

Retorna 404 caso a tarefa não exista ou pertença a outro usuário.

### 9.5. Atualizar tarefa

Método: PUT

Endpoint: /api/tarefas/{id}

#### Requisição

```json
{
    "titulo": "Implementar autenticação JWT",
    "prazo": "2027-01-10",
    "status": "CONCLUIDA",
    "minutos": 120
}
```

#### Resposta — 200 OK

```json
{
    "id": 20,
    "metaId": 10,
    "titulo": "Implementar autenticação JWT",
    "prazo": "2027-01-10",
    "status": "CONCLUIDA",
    "minutos": 120,
    "criadaEm": "2026-11-28T21:00:00"
}
```

A atualização utiliza o mesmo DTO e as mesmas validações do cadastro.

A alteração do status atualiza automaticamente o progresso da meta.

### 9.6. Excluir tarefa

Método: DELETE

Endpoint: /api/tarefas/{id}

Resposta: 204 No Content.

Após a exclusão, o progresso da meta é recalculado automaticamente.

### 9.7. Status disponíveis

| Status | Significado |
|---|---|
| PENDENTE | Atividade ainda não iniciada |
| EM_ANDAMENTO | Atividade em execução |
| CONCLUIDA | Atividade finalizada |

### 9.8. Regras de negócio das tarefas

- Toda tarefa pertence a uma meta.
- A meta deve pertencer ao usuário autenticado.
- Não são permitidos minutos negativos.
- O status deve corresponder aos valores do enum.
- A data de criação é definida pelo banco de dados.
- Não é possível transferir uma tarefa para outra meta pelo endpoint de atualização.
- Usuários não podem consultar, modificar ou excluir tarefas de terceiros.

### 9.9. Consultas estruturadas e processamento FIFO

Todas as operações abaixo exigem JWT e utilizam exclusivamente os dados do usuário autenticado. Os objetos retornados seguem os DTOs de meta e tarefa já apresentados.

| Método e caminho | Comportamento | Resposta de sucesso |
|---|---|---|
| GET /api/metas/ordenadas | Merge Sort por prioridade decrescente, prazo e ID | 200, lista de metas |
| GET /api/tarefas/ordenadas | Bubble Sort por prazo e ID | 200, lista de tarefas |
| GET /api/tarefas/busca?titulo=jwt | Busca linear por trecho do título, sem distinguir maiúsculas e minúsculas | 200, lista de tarefas |
| GET /api/tarefas/busca-binaria/20 | Ordenação por ID com Merge Sort e busca binária | 200, objeto da tarefa |
| GET /api/tarefas/fila | Fila FIFO por criação e ID, excluindo concluídas | 200, lista de tarefas |
| GET /api/tarefas/fila/proxima | Consulta o primeiro elemento sem alterar seu status | 200, objeto da tarefa |
| PATCH /api/tarefas/fila/concluir | Conclui a primeira tarefa, sem corpo de requisição | 200, objeto atualizado |

- Listas sem resultados retornam `[]`.
- Busca por título em branco ou ausente e ID inválido: 400.
- Busca binária sem resultado, consulta ou conclusão de fila vazia: 404.
- Token ausente ou inválido: 401.
- A conclusão preserva título, prazo e minutos, altera o status para `CONCLUIDA` e aciona o recálculo de progresso da meta.
- A fila é reconstruída por requisição a partir das tarefas persistidas. Não há garantia de consumo exclusivo sob concorrência; PATCH não deve ser repetido automaticamente após falha de comunicação.

Exemplo de conclusão (PowerShell, ambiente Docker, token válido já obtido):

```powershell
Invoke-RestMethod -Method Patch -Uri 'http://localhost:8081/api/tarefas/fila/concluir' -Headers @{Authorization="Bearer $token"}
```

## 10. Cálculo de progresso

O progresso das metas é calculado pelo banco de dados.

### Fórmula

    Progresso = (Tarefas concluídas / Total de tarefas) × 100

Quando uma meta não possui tarefas, seu progresso é igual a zero.

### Exemplo

| Total de tarefas | Concluídas | Progresso |
|---:|---:|---:|
| 0 | 0 | 0% |
| 4 | 0 | 0% |
| 4 | 1 | 25% |
| 4 | 2 | 50% |
| 4 | 3 | 75% |
| 4 | 4 | 100% |

A função fn_progresso realiza o cálculo.

A trigger tr_progresso atualiza o progresso após operações de inserção, atualização ou exclusão de tarefas.

O frontend deve consultar novamente a meta após alterar suas tarefas para obter o progresso atualizado.

## 11. Códigos de resposta HTTP

| Código | Nome | Significado |
|---|---|---|
| 200 | OK | Operação realizada com sucesso |
| 201 | Created | Recurso criado |
| 204 | No Content | Operação concluída sem corpo |
| 400 | Bad Request | Dados ou parâmetros inválidos |
| 401 | Unauthorized | Autenticação necessária ou inválida |
| 403 | Forbidden | Acesso negado |
| 404 | Not Found | Recurso não encontrado |
| 409 | Conflict | Conflito de dados |
| 405 | Method Not Allowed | Método não permitido, quando tratado pelo MVC |
| 415 | Unsupported Media Type | Tipo de mídia não suportado |
| 500 | Internal Server Error | Erro interno inesperado |
| 503 | Service Unavailable | Falha de acesso a recurso de dados tratada |

Respostas 204 não possuem corpo JSON.

## 12. Tratamento de erros

A API possui tratamento centralizado das exceções previstas e dos erros de autenticação e autorização.

### Estrutura padrão

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 400,
    "erro": "Erro de validação",
    "mensagem": "Existem campos inválidos na requisição",
    "caminho": "/api/usuarios",
    "campos": {}
}
```

### Campos da resposta

| Campo | Descrição |
|---|---|
| timestamp | Data e horário do erro |
| status | Código HTTP |
| erro | Classificação do erro |
| mensagem | Descrição do problema |
| caminho | Endpoint solicitado |
| campos | Erros associados aos campos da requisição |

### 12.1. Erro de validação — 400

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 400,
    "erro": "Erro de validação",
    "mensagem": "Existem campos inválidos na requisição",
    "caminho": "/api/usuarios",
    "campos": {
        "nome": "O nome é obrigatório"
    }
}
```

As mensagens específicas dos campos dependem das validações definidas nos DTOs.

### 12.2. Credenciais inválidas — 401

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 401,
    "erro": "Não autorizado",
    "mensagem": "E-mail ou senha inválidos",
    "caminho": "/api/auth/login",
    "campos": {}
}
```

### 12.3. Token inválido ou ausente — 401

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 401,
    "erro": "Não autorizado",
    "mensagem": "Autenticação necessária ou token inválido",
    "caminho": "/api/metas",
    "campos": {}
}
```

O mecanismo de segurança também retorna o cabeçalho:

    WWW-Authenticate: Bearer

### 12.4. Acesso negado — 403

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 403,
    "erro": "Acesso negado",
    "mensagem": "Você não possui permissão para acessar este recurso",
    "caminho": "/api/categorias",
    "campos": {}
}
```

### 12.5. Recurso não encontrado — 404

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 404,
    "erro": "Recurso não encontrado",
    "mensagem": "Meta não encontrada",
    "caminho": "/api/metas/999",
    "campos": {}
}
```

### 12.6. Conflito de dados — 409

```json
{
    "timestamp": "2026-11-28T21:00:00",
    "status": 409,
    "erro": "Conflito de dados",
    "mensagem": "Este e-mail já está cadastrado",
    "caminho": "/api/usuarios",
    "campos": {}
}
```

### 12.7. Erros internos — 500 e 503

O GlobalExceptionHandler trata exceções inesperadas alcançadas pelo mecanismo MVC com resposta genérica 500, sem expor detalhes internos. `DataAccessResourceFailureException` recebe 503. Exceções HTTP do Spring tratadas como ErrorResponse preservam status e cabeçalhos. Exceções de autenticação e autorização são encaminhadas ao mecanismo de segurança.

### 12.8. Limitações do tratamento de erros

Rejeições de CORS, falhas em filtros e erros fora do alcance do handler podem apresentar formatos diferentes da estrutura JSON padronizada. A resposta 503 foi testada diretamente no handler, não mediante interrupção real do banco.

O frontend deve estar preparado para tratar respostas sem corpo, respostas não JSON e falhas de comunicação.

## 13. Controle de acesso

### Matriz de autorização

| Operação | Não autenticado | Autenticado |
|---|---|---|
| Cadastro | Permitido | Permitido |
| Login | Permitido | Permitido |
| Consultar próprio perfil | Negado | Permitido |
| Consultar categorias | Negado | Permitido |
| Consultar tecnologias | Negado | Permitido |
| Alterar catálogos | Negado | Negado |
| Gerenciar próprias metas | Negado | Permitido |
| Gerenciar próprias tarefas | Negado | Permitido |
| Acessar metas de terceiros | Negado | Negado |
| Acessar tarefas de terceiros | Negado | Negado |
| Listar todos os usuários | Negado | Negado |

A API retorna 404 para tentativas de acesso a metas e tarefas pertencentes a outros usuários, evitando revelar a existência desses recursos.

## 14. Configuração CORS

A API possui configuração restritiva de Cross-Origin Resource Sharing.

### Origem padrão permitida

    http://localhost:3000

### Métodos permitidos

- GET
- POST
- PUT
- PATCH
- DELETE
- OPTIONS

### Cabeçalhos permitidos

- Authorization
- Content-Type
- Accept

### Configurações adicionais

- Allow Credentials: false
- Max Age: 3600 segundos

A origem permitida pode ser alterada pela variável de ambiente APP_CORS_ALLOWED_ORIGIN.

O cliente deve utilizar o cabeçalho Authorization para autenticação, em vez de depender de cookies de sessão.

## 15. Integração com o frontend

### Fluxo de autenticação

1. O usuário informa e-mail e senha.
2. O frontend envia POST /api/auth/login.
3. O backend valida as credenciais.
4. O backend retorna o token JWT.
5. O frontend utiliza o token nas requisições protegidas.
6. O frontend consulta GET /api/usuarios/me.
7. O frontend disponibiliza as funcionalidades autenticadas.
8. Quando o token expirar, o usuário deverá autenticar-se novamente.

### Fluxo de cadastro de metas

1. Consultar GET /api/categorias.
2. Consultar GET /api/tecnologias.
3. Preencher os dados da meta.
4. Enviar POST /api/metas.
5. Atualizar a listagem de metas.

### Fluxo de gerenciamento de tarefas

1. Selecionar uma meta.
2. Consultar GET /api/metas/{metaId}/tarefas.
3. Cadastrar ou atualizar uma tarefa.
4. Atualizar a listagem de tarefas.
5. Consultar novamente a meta.
6. Exibir o progresso atualizado.

### Recomendações para o frontend

- Centralizar as chamadas HTTP.
- Centralizar o gerenciamento da autenticação.
- Não registrar tokens ou senhas em logs.
- Tratar erros de validação por campo.
- Tratar respostas 401 e expiração de tokens.
- Tratar respostas 403 e 404.
- Implementar indicadores de carregamento.
- Implementar estados de listas vazias.
- Solicitar confirmação antes de excluir recursos.
- Atualizar o progresso após alterações nas tarefas.
- Evitar armazenamento persistente desnecessário de tokens.
- Utilizar HTTPS em produção.

## 16. Exemplos de consumo com JavaScript

### Login

```javascript
const response = await fetch(
    "http://localhost:8080/api/auth/login",
    {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            email: "estudante@example.test",
            senha: "SenhaFicticia123!"
        })
    }
);

if (!response.ok) {
    throw new Error("Falha na autenticação");
}

const dados = await response.json();
const token = dados.token;
```

### Consultar metas

```javascript
const response = await fetch(
    "http://localhost:8080/api/metas",
    {
        method: "GET",
        headers: {
            "Authorization": `Bearer ${token}`,
            "Accept": "application/json"
        }
    }
);

if (!response.ok) {
    throw new Error("Falha ao consultar metas");
}

const metas = await response.json();
```

Os exemplos utilizam credenciais fictícias e não representam uma implementação completa do gerenciamento de autenticação do frontend.

## 17. Limitações da versão atual

- Não possui refresh token.
- Não possui revogação de tokens.
- Não possui recuperação de senha.
- Não possui atualização de perfil pela API.
- Não possui exclusão de conta pela API.
- Não possui perfil administrativo.
- Não possui paginação das listagens.
- Não possui filtros avançados além da busca por título e ID implementada.
- Não possui limitação de requisições.
- Não possui endpoint de relatórios.
- Swagger gerado automaticamente, sem descrição exaustiva de todos os códigos de erro.
- Fila sem controle de consumo concorrente exclusivo.
- Não possui configuração completa de produção.

Essas funcionalidades poderão ser implementadas em versões futuras.

## 18. Status da API

| Recurso | Situação |
|---|---|
| Cadastro de usuários | Implementado |
| Autenticação JWT | Implementado |
| Consulta de perfil | Implementado |
| Consulta de categorias | Implementado |
| Consulta de tecnologias | Implementado |
| CRUD de metas | Implementado |
| CRUD de tarefas | Implementado |
| Cálculo automático de progresso | Implementado |
| Validação de dados | Implementado |
| Tratamento de exceções previstas e 5xx no MVC | Implementado |
| Fila, buscas e ordenações | Implementado |
| Swagger / OpenAPI | Validado |
| Docker Compose | Validado |
| Controle de acesso | Implementado |
| CORS | Implementado |
| Testes automatizados | 203/203 aprovados em 30/11/2026 |
| Integração com frontend | Pendente |

## 19. Utilização do Swagger

1. Abra http://localhost:8081/swagger-ui.html no Docker (8080 na execução nativa).
2. Execute POST /api/auth/login com credenciais de teste válidas.
3. Copie o token retornado e cole no campo Value do botão Authorize, sem prefixo Bearer.
4. Execute GET /api/usuarios/me e demais consultas autenticadas.

A auditoria de 30/11/2026 identificou 31 operações e o esquema bearerAuth; o perfil sem token retornou 401. As consultas autenticadas pelo Swagger foram aprovadas conforme validação informada, inclusive fila vazia com `[]`. A documentação é pública no ambiente local e não substitui a política de segurança.

## 20. Informações do projeto

- Projeto: DevTask.
- Curso: Análise e Desenvolvimento de Sistemas.
- Desenvolvedor: Murilo Pussa de Lima Filho.
- Ano: 2026.
- Repositório: https://github.com/pussadev/DevTask

---

DevTask — Documentação técnica da API REST.
