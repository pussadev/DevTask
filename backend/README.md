# DevTask — Backend

## 1. Sobre o projeto

O DevTask é um sistema de gerenciamento de metas e tarefas de estudo, desenvolvido como Projeto Integrador do curso de Análise e Desenvolvimento de Sistemas (ADS).

O sistema tem como objetivo auxiliar estudantes de programação na organização dos estudos, no acompanhamento de objetivos e no monitoramento do progresso de aprendizagem.

O backend disponibiliza uma API REST responsável pelas regras de negócio, autenticação, segurança, validação de dados e integração com o banco de dados.

## 2. Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| Java 21 | Linguagem de programação |
| Spring Boot 4.2.0 | Framework de desenvolvimento |
| Spring Web MVC | Desenvolvimento da API REST |
| Spring Data JPA | Persistência de dados |
| Hibernate | Mapeamento objeto-relacional |
| Spring Security | Autenticação e autorização |
| JWT / JJWT 0.13.0 | Autenticação baseada em tokens |
| BCrypt | Proteção das senhas dos usuários |
| Jakarta Validation | Validação de dados |
| Microsoft SQL Server 2025 | Banco de dados relacional |
| Maven | Gerenciamento de dependências e build |
| JUnit | Testes automatizados |
| MockMvc | Testes da API REST |
| Git e GitHub | Controle de versão |
| Springdoc OpenAPI 3.2.1 | Documentação Swagger |
| Docker Compose | Execução isolada da API e banco |

## 3. Arquitetura

O backend utiliza uma arquitetura em camadas, promovendo separação de responsabilidades, organização, manutenção e testabilidade.

Fluxo principal de uma requisição:

Cliente HTTP
    |
    v
Spring Security / JWT
    |
    v
Controller
    |
    v
Service
    |
    v
Repository
    |
    v
SQL Server

### Responsabilidades das camadas

- Controller: recebe requisições HTTP e retorna respostas.
- Service: implementa as regras de negócio.
- Repository: realiza operações de persistência.
- Model: representa as entidades do domínio.
- DTO: define os contratos de entrada e saída da API.
- Security: implementa autenticação e autorização.
- Exception: centraliza o tratamento de erros.
- Config: configura os componentes da aplicação.
- Interfaces: contratos de consultas estruturadas.
- Structures: implementações genéricas de fila, busca e ordenação.
- Service/base: classe abstrata para reaproveitamento do fluxo de consultas.

## 4. Estrutura de diretórios

    backend/
    ├── .mvn/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/devtask/
    │   │   │   ├── config/
    │   │   │   ├── controller/
    │   │   │   ├── dto/
    │   │   │   ├── exception/
    │   │   │   ├── model/
    │   │   │   ├── repository/
    │   │   │   ├── security/
    │   │   │   ├── interfaces/
    │   │   │   ├── structures/
    │   │   │   ├── service/
    │   │   │   └── DevtaskApplication.java
    │   │   └── resources/
    │   │       └── application.properties
    │   └── test/
    │       └── java/com/devtask/
    ├── .gitattributes
    ├── .gitignore
    ├── .env.example
    ├── mvnw
    ├── mvnw.cmd
    ├── pom.xml
    ├── README.md
    ├── API.md
    ├── TESTES.md
    ├── ESTRUTURA_DE_DADOS.md
    ├── POO.md
    ├── Dockerfile
    └── .dockerignore

## 5. Funcionalidades implementadas

### Usuários

- Cadastro de usuários.
- Validação dos dados cadastrais.
- Normalização de endereços de e-mail.
- Verificação de e-mails duplicados.
- Armazenamento seguro de senhas com BCrypt.
- Consulta do perfil autenticado.

### Autenticação

- Login com e-mail e senha.
- Geração de tokens JWT.
- Validação da assinatura dos tokens.
- Validação da expiração dos tokens.
- Identificação do usuário autenticado.
- Autenticação sem estado de sessão no servidor.

### Metas

- Cadastro de metas de estudo.
- Listagem de metas do usuário.
- Consulta individual.
- Atualização de metas.
- Exclusão de metas.
- Definição de prioridades.
- Definição de prazos.
- Associação com categorias e tecnologias.
- Acompanhamento automático do progresso.

### Tarefas

- Cadastro de tarefas vinculadas às metas.
- Listagem de tarefas por meta.
- Listagem de tarefas do usuário.
- Consulta individual.
- Atualização de tarefas.
- Exclusão de tarefas.
- Registro de minutos de estudo.
- Controle de status.

Os status disponíveis são:

- PENDENTE
- EM_ANDAMENTO
- CONCLUIDA

### Categorias e tecnologias

- Consulta de categorias.
- Consulta de tecnologias.
- Associação de categorias e tecnologias às metas.
- Operações administrativas implementadas na camada de serviço.

As operações de escrita dos catálogos estão bloqueadas pela configuração atual de segurança da API.

### Estruturas de dados

- Fila FIFO de tarefas não concluídas, por data de criação e ID.
- Consulta e conclusão da próxima tarefa, com atualização do progresso pelo banco.
- Busca linear por título e busca binária por ID.
- Bubble Sort para tarefas por prazo e ID; Merge Sort para metas por prioridade decrescente, prazo e ID, e preparação das buscas e fila.
- Interface `ConsultaEstruturada` e classe abstrata `ConsultaEstruturadaService` (Template Method).

Veja [Estruturas de dados](ESTRUTURA_DE_DADOS.md) e [POO](POO.md). A fila é reconstruída em memória a partir das tarefas persistidas, sem garantia de consumo exclusivo concorrente.

## 6. Banco de dados

O backend utiliza Microsoft SQL Server e está integrado ao banco de dados DevTask.

### Tabelas

| Tabela | Responsabilidade |
|---|---|
| Usuario | Dados dos usuários |
| Categoria | Categorias de estudo |
| Tecnologia | Tecnologias estudadas |
| Meta | Metas de aprendizagem |
| Tarefa | Atividades vinculadas às metas |
| MetaTecnologia | Associação entre metas e tecnologias |

### Recursos do banco

- Chaves primárias.
- Chaves estrangeiras.
- Restrições de integridade.
- Restrições de unicidade.
- Índices.
- Exclusão em cascata nas relações previstas.
- Função para cálculo do progresso.
- Trigger para atualização automática do progresso.
- Procedure para geração de relatórios.

O Hibernate utiliza a configuração ddl-auto=validate, evitando alterações automáticas na estrutura do banco de dados.

Os scripts e a documentação da modelagem estão disponíveis no diretório database do repositório.

## 7. Segurança

A segurança do backend foi implementada utilizando Spring Security, JWT e BCrypt.

### Mecanismos implementados

- Autenticação baseada em JWT.
- Assinatura de tokens utilizando HS256.
- Chave JWT de 256 bits.
- Expiração de tokens em 3600 segundos.
- Validação do emissor do token.
- Verificação da existência do usuário autenticado.
- Controle de acesso aos recursos.
- Isolamento das metas e tarefas por usuário.
- Proteção contra acesso a recursos de outros usuários.
- Senhas protegidas com BCrypt de custo 12.
- Configuração restritiva de CORS.
- Credenciais fornecidas por variáveis de ambiente.
- Tratamento padronizado de erros de autenticação e autorização.
- Bloqueio de rotas não autorizadas por padrão.

### Rotas públicas

| Método | Endpoint |
|---|---|
| POST | /api/usuarios |
| POST | /api/auth/login |

As demais operações disponíveis da API exigem autenticação; seis operações de escrita dos catálogos permanecem bloqueadas. A documentação Swagger/OpenAPI possui caminhos GET públicos específicos, sem liberar os recursos privados.

### Limitações e melhorias futuras

A configuração atual é destinada ao ambiente acadêmico e de desenvolvimento local.

Antes da disponibilização em produção, recomenda-se:

- Utilizar HTTPS.
- Utilizar certificados confiáveis na conexão com o banco.
- Implementar limitação de requisições.
- Implementar mecanismos de revogação de tokens.
- Implementar gerenciamento seguro de segredos.
- Estabelecer políticas de rotação de credenciais.
- Realizar auditorias de segurança mais abrangentes.
- Configurar monitoramento e registro de eventos.

## 8. Pré-requisitos

Para executar o backend localmente, é necessário possuir:

- Java Development Kit 21.
- Microsoft SQL Server.
- Banco de dados DevTask configurado.
- Login do SQL Server com as permissões necessárias.
- Git.
- Terminal PowerShell ou equivalente.

O Maven Wrapper está incluído no projeto, dispensando uma instalação global do Maven.

O Visual Studio Code é utilizado como ambiente de desenvolvimento.

## 9. Configuração do ambiente

### 9.1. Clonar o repositório

    git clone https://github.com/pussadev/DevTask.git
    cd DevTask/backend

### 9.2. Configurar o banco de dados

Execute os scripts disponíveis no diretório database, seguindo a documentação correspondente.

A configuração padrão utiliza:

- Host: localhost
- Porta: 1433
- Banco de dados: DevTask
- Usuário: devtask_app

O SQL Server deve estar configurado para aceitar conexões TCP/IP e autenticação SQL Server.

### 9.3. Configurar as variáveis de ambiente

| Variável | Obrigatória | Valor padrão |
|---|---|---|
| DB_USERNAME | Não | devtask_app |
| DB_PASSWORD | Sim | Nenhum |
| JWT_SECRET | Sim | Nenhum |
| SERVER_ADDRESS | Não | 127.0.0.1 |
| SHOW_SQL | Não | false |
| APP_CORS_ALLOWED_ORIGIN | Não | http://localhost:3000 |

No PowerShell, configure o usuário:

    $env:DB_USERNAME = "devtask_app"

Informe a senha sem exibi-la durante a digitação:

    $senha = Read-Host "Senha do SQL Server" -AsSecureString
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $senha).Password
    Remove-Variable senha

Gere uma chave JWT aleatória:

    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($bytes)
    $rng.Dispose()
    Remove-Variable bytes, rng

As variáveis configuradas dessa maneira permanecem disponíveis durante a sessão atual do terminal.

A geração de uma nova chave JWT invalida os tokens assinados com a chave anterior.

Nunca compartilhe ou versione credenciais reais.

O arquivo .env.example serve como referência das variáveis necessárias. O Spring Boot não carrega automaticamente arquivos .env nesta configuração.

## 10. Executando a aplicação

No Windows:

    .\mvnw.cmd spring-boot:run

No Linux ou macOS:

    ./mvnw spring-boot:run

A API estará disponível, por padrão, em:

    http://localhost:8080

### Execução alternativa com Docker

Na raiz do repositório, configure `.env.docker` conforme [guia Docker](../docs/DOCKER.md) e execute `docker compose --env-file .env.docker up -d --build`. A API Docker usa a porta 8081 do host e um banco separado do SQL Server local. O volume preserva dados entre recriações normais dos containers.

## 11. API REST

A API utiliza JSON como formato de comunicação e os métodos HTTP adequados para cada operação.

### Recursos disponíveis

| Recurso | Caminho |
|---|---|
| Autenticação | /api/auth |
| Usuários | /api/usuarios |
| Categorias | /api/categorias |
| Tecnologias | /api/tecnologias |
| Metas | /api/metas |
| Tarefas | /api/tarefas |

### Autenticação das requisições

Após realizar o login, o cliente deve enviar o token JWT no cabeçalho Authorization:

    Authorization: Bearer SEU_TOKEN_JWT

### Códigos HTTP utilizados

| Código | Significado |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Recurso criado |
| 204 | Operação concluída sem conteúdo |
| 400 | Requisição inválida |
| 401 | Autenticação necessária ou inválida |
| 403 | Acesso negado |
| 404 | Recurso não encontrado |
| 409 | Conflito de dados |
| 405 | Método não permitido |
| 415 | Tipo de mídia não suportado |
| 500 | Erro interno do servidor |
| 503 | Falha de acesso a recurso de dados tratada |

A documentação detalhada dos 31 endpoints está disponível em [API.md](API.md). São 2 públicos, 23 autenticados disponíveis e 6 bloqueados.

Swagger UI: http://localhost:8080/swagger-ui.html (nativo) ou http://localhost:8081/swagger-ui.html (Docker). OpenAPI JSON: `/v3/api-docs`. Faça login e informe apenas o token no botão Authorize. A documentação não altera a autorização real dos endpoints.

## 12. Testes automatizados

O backend possui testes unitários e de integração.

| Classe | Quantidade |
|---|---:|
| DevtaskApplicationTests | 1 |
| ModelIntegrationTest | 6 |
| RepositoryIntegrationTest | 6 |
| DTOValidationTest | 13 |
| ServiceIntegrationTest | 11 |
| ControllerIntegrationTest | 15 |
| ExceptionIntegrationTest | 10 |
| JwtServiceTest | 12 |
| SecurityIntegrationTest | 25 |
| BubbleSortTest | 16 |
| BuscaBinariaTest | 16 |
| BuscaLinearTest | 15 |
| FilaTest | 12 |
| MergeSortTest | 17 |
| EstruturaDadosIntegrationTest | 18 |
| GlobalExceptionHandlerTest | 10 |
| Total | 203 |

### Resultado da validação

- Testes executados: 203 em 16 classes.
- Falhas: 0.
- Erros: 0.
- Testes ignorados: 0.
- Taxa de aprovação: 100%.
- Resultado da auditoria Surefire: REGRESSAO GERAL APROVADA.
- Data da validação: 30/11/2026.

Resultado informado pelo responsável pelo desenvolvimento após a execução da suíte.

### Executar os testes

No Windows:

    .\mvnw.cmd test

No Linux ou macOS:

    ./mvnw test

Para recompilar e executar todos os testes:

    .\mvnw.cmd clean test

Os testes de integração necessitam do banco de dados configurado, dos registros iniciais esperados e das variáveis de ambiente necessárias.

Recomenda-se utilizar um banco de dados exclusivo para testes em ambientes compartilhados ou de produção.

Os detalhes da estratégia de testes estão disponíveis em TESTES.md.

## 13. Boas práticas aplicadas

- Separação de responsabilidades.
- Arquitetura em camadas.
- Programação orientada a objetos.
- Encapsulamento.
- Injeção de dependências.
- Uso de interfaces de persistência.
- Utilização de DTOs.
- Validação de dados.
- Tratamento centralizado de exceções.
- Gerenciamento de transações.
- Controle de acesso por usuário.
- Externalização de credenciais.
- Testes automatizados.
- Controle de versão com Git.

## 14. Status do desenvolvimento

| Etapa | Situação |
|---|---|
| Configuração do ambiente | Concluída |
| Integração com banco de dados | Concluída |
| Model | Concluída |
| Repository | Concluída |
| DTO | Concluída |
| Service | Concluída |
| Controller | Concluída |
| Exception | Concluída |
| Security - escopo acadêmico | Concluída |
| Testes automatizados | Concluída |
| Estruturas de dados e POO | Concluída |
| Docker Compose e persistência | Validados |
| Swagger e autenticação pela interface | Validados |
| Documentação técnica | Atualizada, aguardando aplicação local |
| Versionamento final | Pendente |
| Integração com frontend | Pendente |

## 15. Informações acadêmicas

- Projeto: DevTask.
- Curso: Análise e Desenvolvimento de Sistemas.
- Período: 2º período.
- Natureza: Projeto Integrador.
- Desenvolvedor: Murilo Pussa de Lima Filho.
- Ano: 2026.

## 16. Repositório

https://github.com/pussadev/DevTask

---

DevTask — Organize seus estudos, acompanhe suas metas e evolua na programação.
