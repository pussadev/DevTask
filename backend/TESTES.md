# DevTask — Documentação de Testes

## 1. Objetivo

Este documento apresenta a estratégia de testes adotada no desenvolvimento do backend do DevTask, os cenários de validação, as ferramentas utilizadas e os resultados obtidos.

Os testes têm como objetivo verificar:

- Funcionamento das regras de negócio.
- Integridade dos dados.
- Comunicação com o banco de dados.
- Validação das requisições.
- Funcionamento dos endpoints.
- Autenticação e autorização.
- Isolamento dos dados entre usuários.
- Tratamento de exceções.
- Cálculo automático do progresso das metas.
- Prevenção de regressões.

## 2. Tecnologias utilizadas

| Tecnologia | Finalidade |
|---|---|
| JUnit | Desenvolvimento e execução dos testes |
| Spring Boot Test | Testes de integração |
| MockMvc | Simulação de requisições HTTP |
| Spring Security Test | Validação da segurança |
| Spring Data JPA | Validação da persistência |
| Hibernate | Mapeamento objeto-relacional |
| SQL Server | Banco de dados utilizado nos testes de integração |
| Maven Surefire | Execução e geração de relatórios dos testes |
| Jakarta Validation | Validação dos DTOs |
| JJWT | Geração e validação dos tokens JWT |

## 3. Estratégia de testes

O backend utiliza uma combinação de testes unitários e testes de integração.

### 3.1. Testes unitários

Validam componentes específicos de maneira isolada.

São utilizados principalmente para verificar:

- Validação dos DTOs.
- Geração de tokens JWT.
- Validação de tokens JWT.
- Tratamento de entradas inválidas.

### 3.2. Testes de integração

Validam a comunicação entre diferentes componentes da aplicação.

São utilizados para verificar:

- Inicialização do contexto Spring.
- Mapeamento das entidades.
- Operações dos repositories.
- Regras de negócio dos services.
- Funcionamento dos controllers.
- Tratamento de exceções.
- Integração com o SQL Server.
- Configuração do Spring Security.

### 3.3. Testes de segurança

Validam os mecanismos de autenticação e autorização.

Os principais objetivos são:

- Impedir acessos não autenticados.
- Rejeitar tokens inválidos.
- Impedir acessos a recursos de outros usuários.
- Proteger os catálogos compartilhados.
- Validar a configuração CORS.

### 3.4. Testes manuais

Complementam os testes automatizados por meio de requisições HTTP realizadas contra a aplicação em execução.

Esses testes permitem verificar o comportamento real da API no ambiente local.

## 4. Estrutura dos testes

    src/test/java/com/devtask/
    ├── DevtaskApplicationTests.java
    ├── ModelIntegrationTest.java
    ├── RepositoryIntegrationTest.java
    ├── DTOValidationTest.java
    ├── ServiceIntegrationTest.java
    ├── ControllerIntegrationTest.java
    ├── ExceptionIntegrationTest.java
    ├── JwtServiceTest.java
    ├── SecurityIntegrationTest.java
    ├── EstruturaDadosIntegrationTest.java
    ├── GlobalExceptionHandlerTest.java
    └── structures/
        ├── queue/FilaTest.java
        ├── search/BuscaLinearTest.java
        ├── search/BuscaBinariaTest.java
        ├── sort/BubbleSortTest.java
        └── sort/MergeSortTest.java

## 5. Inventário dos testes automatizados

| Classe | Quantidade | Tipo predominante |
|---|---:|---|
| BubbleSortTest | 16 | Unitário |
| BuscaBinariaTest | 16 | Unitário |
| BuscaLinearTest | 15 | Unitário |
| ControllerIntegrationTest | 15 | Integração |
| DevtaskApplicationTests | 1 | Integração |
| DTOValidationTest | 13 | Validação isolada |
| EstruturaDadosIntegrationTest | 18 | Integração |
| ExceptionIntegrationTest | 10 | Integração |
| FilaTest | 12 | Unitário |
| GlobalExceptionHandlerTest | 10 | Unitário |
| JwtServiceTest | 12 | Unitário |
| MergeSortTest | 17 | Unitário |
| ModelIntegrationTest | 6 | Integração |
| RepositoryIntegrationTest | 6 | Integração |
| SecurityIntegrationTest | 25 | Integração |
| ServiceIntegrationTest | 11 | Integração |
| **Total** | **203** | Suíte completa |

## 6. Teste de inicialização

Classe: DevtaskApplicationTests.java

Quantidade: 1 teste.

### Objetivo

Verificar se o contexto da aplicação Spring Boot pode ser inicializado corretamente.

### Aspectos relacionados

- Carregamento das configurações.
- Inicialização dos componentes.
- Injeção de dependências.
- Configuração da aplicação.
- Disponibilidade da infraestrutura necessária.

## 7. Testes da camada Model

Classe: ModelIntegrationTest.java

Quantidade: 6 testes.

### Objetivo

Verificar o mapeamento das entidades Java para as tabelas do banco de dados.

### Entidades relacionadas

| Entidade | Tabela |
|---|---|
| Usuario | Usuario |
| Categoria | Categoria |
| Tecnologia | Tecnologia |
| Meta | Meta |
| Tarefa | Tarefa |
| MetaTecnologia | MetaTecnologia |

### Aspectos relacionados

- Mapeamento objeto-relacional.
- Identificadores das entidades.
- Relacionamentos entre entidades.
- Chaves compostas.
- Recuperação de registros existentes.
- Compatibilidade com a estrutura do SQL Server.

## 8. Testes da camada Repository

Classe: RepositoryIntegrationTest.java

Quantidade: 6 testes.

### Objetivo

Verificar o funcionamento das operações de persistência e das consultas utilizadas pela aplicação.

### Repositories relacionados

- UsuarioRepository.
- CategoriaRepository.
- TecnologiaRepository.
- MetaRepository.
- TarefaRepository.
- MetaTecnologiaRepository.

### Aspectos relacionados

- Recuperação de usuários.
- Consultas de categorias e tecnologias.
- Recuperação de metas.
- Recuperação de tarefas.
- Consulta de associações entre metas e tecnologias.
- Consultas relacionadas aos proprietários dos recursos.

## 9. Testes de validação dos DTOs

Classe: DTOValidationTest.java

Quantidade: 13 testes.

### Objetivo

Verificar as restrições aplicadas aos dados recebidos pela API.

### Aspectos relacionados

- Campos obrigatórios.
- Limites de caracteres.
- Formato de e-mail.
- Validação de senhas.
- Identificadores positivos.
- Datas obrigatórias.
- Intervalo de prioridades.
- Status das tarefas.
- Quantidade de minutos.
- Validação de listas de tecnologias.

### Principais regras de validação

| Campo | Regra |
|---|---|
| Nome do usuário | Obrigatório, até 100 caracteres |
| E-mail | Formato válido, até 254 caracteres |
| Senha de cadastro | Entre 8 e 64 caracteres |
| Título de meta | Obrigatório, até 120 caracteres |
| Título de tarefa | Obrigatório, até 120 caracteres |
| Prioridade | Entre 1 e 3 |
| Minutos | Maior ou igual a zero |
| Identificadores de associação | Positivos e não nulos |
| Prazo | Obrigatório |
| Status | Valor válido do enum StatusTarefa |

A validação adicional do limite de 72 bytes das senhas em UTF-8 é realizada na camada Service.

## 10. Testes da camada Service

Classe: ServiceIntegrationTest.java

Quantidade: 11 testes.

### Objetivo

Verificar as regras de negócio e a integração dos serviços com o banco de dados.

### Cenários contemplados

- Cadastro de usuários.
- Proteção das senhas com BCrypt.
- Rejeição de e-mails duplicados.
- Autenticação com credenciais válidas.
- Rejeição de credenciais inválidas.
- Operações de categorias.
- Operações de tecnologias.
- Cadastro de metas.
- Atualização de associações com tecnologias.
- Tratamento de associações duplicadas.
- Restrição de acesso a metas de terceiros.
- Restrição de acesso a tarefas de terceiros.
- Atualização automática do progresso das metas.

Os cenários acima podem ser agrupados em um mesmo método de teste.

### Progresso das metas

A integração entre o backend e os mecanismos do banco de dados permite verificar a atualização do progresso após operações sobre as tarefas.

Exemplo de cenário:

| Situação | Progresso esperado |
|---|---:|
| Meta sem tarefas | 0% |
| Duas tarefas pendentes | 0% |
| Uma de duas tarefas concluída | 50% |
| Duas tarefas concluídas | 100% |
| Todas as tarefas removidas | 0% |

O cálculo é realizado pela função fn_progresso e atualizado pela trigger tr_progresso.

## 11. Testes da camada Controller

Classe: ControllerIntegrationTest.java

Quantidade: 15 testes.

### Objetivo

Verificar o comportamento dos endpoints da API REST utilizando MockMvc.

### Recursos relacionados

- Cadastro de usuários.
- Autenticação.
- Categorias.
- Tecnologias.
- Metas.
- Tarefas.

### Aspectos relacionados

- Recebimento de requisições JSON.
- Validação dos dados enviados.
- Serialização das respostas.
- Códigos de resposta HTTP.
- Criação de recursos.
- Consulta de recursos.
- Atualização de recursos.
- Exclusão de recursos.
- Aplicação das regras de autenticação.
- Bloqueio das operações de escrita dos catálogos.

### Códigos HTTP relacionados

| Código | Significado |
|---|---|
| 200 | Operação realizada com sucesso |
| 201 | Recurso criado |
| 204 | Operação concluída sem conteúdo |
| 400 | Requisição inválida |
| 401 | Não autorizado |
| 403 | Acesso negado |
| 404 | Recurso não encontrado |
| 409 | Conflito de dados |

A validação desses códigos é distribuída entre os testes de controllers, exceções e segurança.

## 12. Testes de tratamento de exceções

Classe: ExceptionIntegrationTest.java

Quantidade: 10 testes.

### Objetivo

Verificar o tratamento das situações de erro previstas pela aplicação.

### Cenários relacionados

- Dados cadastrais inválidos.
- Credenciais de autenticação inválidas.
- Categoria inexistente.
- Tecnologia inexistente.
- Meta inexistente.
- Tarefa inexistente.
- E-mail duplicado.
- Operações não autorizadas.
- Corpo JSON inválido.
- Parâmetro com formato incompatível.

### Estrutura padronizada dos erros

As respostas de erro tratadas pela aplicação utilizam os seguintes campos:

| Campo | Finalidade |
|---|---|
| timestamp | Data e horário do erro |
| status | Código HTTP |
| erro | Classificação do erro |
| mensagem | Descrição do problema |
| caminho | Endpoint solicitado |
| campos | Erros específicos de validação |

Exemplo ilustrativo:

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

O tratamento global padroniza erros 500 e falhas de acesso a recursos de dados 503 no fluxo MVC. Rejeições CORS e falhas fora desse fluxo podem apresentar formatos diferentes.

## 13. Testes unitários de JWT

Classe: JwtServiceTest.java

Quantidade: 12 testes.

### Objetivo

Verificar a geração, interpretação e validação dos tokens JWT.

### Cenários contemplados

| ID | Cenário | Resultado esperado |
|---|---|---|
| JWT-01 | Gerar token válido | Token gerado |
| JWT-02 | Extrair identificador do usuário | Identificador correto |
| JWT-03 | Verificar tempo de expiração | Tempo configurado |
| JWT-04 | Token malformado | Rejeitado |
| JWT-05 | Assinatura adulterada | Rejeitado |
| JWT-06 | Token expirado | Rejeitado |
| JWT-07 | Emissor incorreto | Rejeitado |
| JWT-08 | Assinatura com chave diferente | Rejeitado |
| JWT-09 | Identificador de usuário inválido | Rejeitado |
| JWT-10 | Chave criptográfica inválida | Rejeitada |
| JWT-11 | Configuração de expiração inválida | Rejeitada |
| JWT-12 | Token sem expiração | Rejeitado |

Os identificadores apresentados são referências documentais dos cenários, não necessariamente os nomes dos métodos Java.

### Configuração JWT

| Propriedade | Valor |
|---|---|
| Algoritmo | HS256 |
| Chave | 256 bits |
| Expiração padrão | 3600 segundos |
| Emissor | devtask |

Os testes unitários utilizam chaves geradas para fins de validação.

## 14. Testes de integração de segurança

Classe: SecurityIntegrationTest.java

Quantidade: 25 testes.

### Objetivo

Verificar a aplicação das regras de autenticação, autorização e isolamento dos recursos.

### Autenticação

| Cenário | Resultado esperado |
|---|---|
| Requisição sem token | 401 |
| Token malformado | 401 |
| Token adulterado | 401 |
| Token expirado | 401 |
| Token de usuário inexistente | 401 |
| Token válido em rota autorizada | 200 |

### Perfil do usuário

| Cenário | Resultado esperado |
|---|---|
| Consultar perfil autenticado | 200 |
| Consultar perfil sem token | 401 |
| Exposição da senha ou hash | Não permitido |

### Isolamento de metas

| Cenário | Resultado esperado |
|---|---|
| Consultar meta própria | 200 |
| Consultar meta de terceiro | 404 |
| Atualizar meta de terceiro | 404 |
| Excluir meta de terceiro | 404 |
| Listar metas | Somente metas próprias |

### Isolamento de tarefas

| Cenário | Resultado esperado |
|---|---|
| Consultar tarefa de terceiro | 404 |
| Atualizar tarefa de terceiro | 404 |
| Excluir tarefa de terceiro | 404 |
| Cadastrar tarefa em meta de terceiro | 404 |
| Listar tarefas de meta de terceiro | 404 |
| Listar tarefas do usuário | Somente tarefas próprias |

### Proteção dos catálogos

| Cenário | Resultado esperado |
|---|---|
| Cadastrar categoria | 403 |
| Atualizar categoria | 403 |
| Excluir categoria | 403 |
| Cadastrar tecnologia | 403 |
| Atualizar tecnologia | 403 |
| Excluir tecnologia | 403 |
| Listar todos os usuários | 403 |

### Configuração CORS

| Cenário | Resultado esperado |
|---|---|
| Preflight de origem autorizada | 200 |
| Preflight de origem não autorizada | 403 |
| Requisição autenticada de origem autorizada | 200 |

Os cenários apresentados representam as verificações realizadas pela suíte, podendo existir múltiplas verificações dentro de um único teste.

## 15. Testes manuais da API

Os testes manuais foram realizados com a aplicação Spring Boot em execução e requisições HTTP enviadas pelo PowerShell.

### Cenários validados

| Cenário | Resultado esperado | Situação informada |
|---|---|---|
| Inicialização do backend | Aplicação disponível | Aprovado |
| Cadastro de usuário temporário | 201 | Aprovado |
| Login com credenciais válidas | 200 | Aprovado |
| Consulta do perfil autenticado | 200 | Aprovado |
| Consulta sem token | 401 | Aprovado |
| Consulta com token inválido | 401 | Aprovado |
| Cadastro não autorizado de categoria | 403 | Aprovado |
| Consulta de meta de outro usuário | 404 | Aprovado |
| Consulta de tarefa de outro usuário | 404 | Aprovado |
| Consulta de tarefas de meta de terceiro | 404 | Aprovado |
| CORS com origem permitida | 200 | Aprovado |
| CORS com origem não permitida | 403 | Aprovado |

### Limpeza dos dados de validação

Foi utilizado um usuário temporário para os testes manuais.

Após a validação, foi realizado um procedimento de identificação, verificação de dependências, exclusão restrita e confirmação da remoção.

A conclusão da limpeza foi informada pelo responsável pelo desenvolvimento.

## 16. Ambiente de testes

| Componente | Configuração |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4.2.0 |
| Banco de dados | Microsoft SQL Server 2025 Express |
| Banco utilizado | DevTask |
| Build | Maven Wrapper |
| IDE | Visual Studio Code |
| Sistema operacional | Windows |
| Terminal | PowerShell |

Os testes de integração dependem da disponibilidade do SQL Server, das configurações de conexão e dos registros iniciais esperados.

## 17. Preparação do ambiente

Antes de executar os testes:

1. Verificar a instalação do Java 21.
2. Verificar se o SQL Server está em execução.
3. Configurar o banco de dados DevTask.
4. Executar os scripts de estrutura e dados iniciais.
5. Configurar as variáveis de ambiente necessárias.
6. Acessar o diretório backend.

### Variáveis obrigatórias

- DB_PASSWORD.
- JWT_SECRET.

### Variáveis opcionais

- DB_USERNAME.
- SERVER_ADDRESS.
- SHOW_SQL.
- APP_CORS_ALLOWED_ORIGIN.

As instruções completas de configuração estão disponíveis no README.md.

## 18. Execução dos testes

### Executar todos os testes

Windows:

    .\mvnw.cmd test

Linux ou macOS:

    ./mvnw test

### Limpar, recompilar e executar os testes

Windows:

    .\mvnw.cmd clean test

Linux ou macOS:

    ./mvnw clean test

### Executar uma classe específica

    .\mvnw.cmd "-Dtest=JwtServiceTest" test

### Executar os testes de segurança

    .\mvnw.cmd "-Dtest=SecurityIntegrationTest" test

### Executar os testes de integração dos serviços

    .\mvnw.cmd "-Dtest=ServiceIntegrationTest" test

### Executar os testes dos controllers

    .\mvnw.cmd "-Dtest=ControllerIntegrationTest" test

### Executar os testes de exceções

    .\mvnw.cmd "-Dtest=ExceptionIntegrationTest" test

## 19. Relatórios de execução

O Maven Surefire gera relatórios no diretório:

    target/surefire-reports/

Esses relatórios podem incluir:

- Quantidade de testes executados.
- Quantidade de falhas.
- Quantidade de erros.
- Quantidade de testes ignorados.
- Tempo de execução.
- Informações sobre falhas individuais.

Os relatórios são gerados localmente e não devem ser versionados junto ao código-fonte.

## 20. Resultado consolidado

Data da validação informada: 30/11/2026.

| Indicador | Resultado informado |
|---|---:|
| Classes de testes | 16 |
| Testes executados | 203 |
| Testes aprovados | 203 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Taxa de aprovação | 100% |
| Resultado da auditoria XML | REGRESSAO GERAL APROVADA |

### Resumo informado da execução

    Tests run: 203, Failures: 0, Errors: 0, Skipped: 0

    REGRESSAO GERAL APROVADA

Os resultados foram confirmados pelo responsável pelo desenvolvimento após a execução da suíte.

Os relatórios originais do Maven Surefire constituem a evidência técnica detalhada e devem ser consultados quando necessário.

## 21. Indicadores de qualidade

### Taxa de aprovação

    Taxa de aprovação = (Testes aprovados / Testes executados) x 100

Resultado informado:

    (203 / 203) x 100 = 100%

### Taxa de falhas

    Taxa de falhas = (Testes com falha / Testes executados) x 100

Resultado informado:

    (0 / 203) x 100 = 0%

### Cobertura de código

A cobertura de código ainda não foi medida por uma ferramenta especializada, como o JaCoCo.

A aprovação de 100% dos testes não significa que 100% das linhas, métodos ou caminhos de execução do código foram testados.

### Distribuição dos testes

| Área | Quantidade |
|---|---:|
| Inicialização | 1 |
| Model | 6 |
| Repository | 6 |
| DTO | 13 |
| Service | 11 |
| Controller | 15 |
| Exception | 10 |
| JWT | 12 |
| Security | 25 |
| Algoritmos e estruturas | 76 |
| Integração das estruturas | 18 |
| Tratamento global de exceções | 10 |
| Total | 203 |

Os testes específicos de JWT e Security representam 37 dos 203 testes, aproximadamente 18,2% da suíte.

## 22. Isolamento e integridade dos testes

Os testes de integração utilizam transações com rollback nos cenários configurados para esse comportamento.

Essa estratégia contribui para:

- Reduzir alterações permanentes nos registros.
- Evitar interferências entre cenários.
- Preservar os dados utilizados como referência.
- Facilitar a repetição dos testes.

Entretanto, operações de identidade do SQL Server podem consumir identificadores mesmo quando uma transação sofre rollback.

Recomenda-se utilizar um banco exclusivo para testes em ambientes compartilhados.

Os testes não devem ser executados contra um banco de produção.

## 23. Problemas encontrados durante a validação

### Bloqueio da pasta target

Durante a execução do comando clean test, o Maven apresentou uma falha ao tentar excluir arquivos da pasta target/classes.

A sincronização do OneDrive ou o uso dos arquivos por outros processos foram considerados possíveis causas.

### Procedimento adotado

1. Encerrar a aplicação, caso estivesse em execução.
2. Remover manualmente a pasta target.
3. Executar novamente os testes com o Maven Wrapper.

Comando utilizado no PowerShell, dentro do diretório backend:

    Remove-Item -Path ".\target" -Recurse -Force

Após a remoção:

    .\mvnw.cmd test

A execução posterior foi informada como bem-sucedida.

### Recomendação

Manter o projeto em um diretório local não sincronizado, caso o problema volte a ocorrer.

A causa exata do bloqueio não foi confirmada.

## 24. Limitações e melhorias futuras

A suíte atual atende ao escopo acadêmico definido para o backend.

As seguintes melhorias poderão ser implementadas:

- Medição de cobertura com JaCoCo.
- Banco de dados exclusivo para testes.
- Testcontainers para isolamento da infraestrutura.
- Testes de desempenho.
- Testes de carga.
- Testes de concorrência.
- Testes de integração contínua.
- Testes de segurança mais abrangentes.
- Testes de ponta a ponta com o frontend.
- Auditoria automatizada de dependências.
- Detecção automatizada de credenciais.
- Validação de configurações de produção.
- Testes de recuperação de falhas.
- Testes de acessibilidade da interface.

A auditoria preliminar de credenciais não identificou segredos reais nas linhas analisadas, mas não substitui uma auditoria completa do código e do histórico Git.

A rotação preventiva das credenciais permanece recomendada.

## 25. Critérios de aceitação

Para considerar a suíte de testes aprovada:

- A aplicação deve compilar corretamente.
- O contexto Spring deve inicializar.
- O banco de dados deve estar acessível.
- Todos os testes previstos devem ser executados.
- Nenhum teste deve apresentar falhas.
- Nenhum teste deve apresentar erros.
- Nenhum teste previsto deve ser ignorado.
- As regras de autenticação devem ser respeitadas.
- O isolamento dos recursos deve ser preservado.
- O Maven deve retornar BUILD SUCCESS.

## 26. Conclusão

A estratégia de testes do DevTask contempla as principais camadas do backend, incluindo persistência, regras de negócio, validação de dados, endpoints, autenticação e autorização.

Conforme o resultado informado da validação realizada em 30/11/2026, os 203 testes automatizados foram aprovados, sem falhas, erros ou testes ignorados.

O backend está apto a avançar para a integração com o frontend dentro do escopo acadêmico estabelecido.

Novas funcionalidades deverão ser acompanhadas de novos testes e da reexecução da suíte existente.

## 27. Validações adicionadas na sprint final

- 76 testes unitários dos cinco algoritmos e estruturas.
- 18 testes de integração de fila, busca, ordenação, progresso, autenticação e CORS PATCH.
- 10 testes diretos do GlobalExceptionHandler, incluindo 500, 503, preservação de status HTTP e ausência de detalhes sensíveis. Não simulam uma indisponibilidade real do SQL Server.
- Docker: inicialização automática, cadastro, login, criação de meta e tarefa, conclusão e persistência após recriação dos containers, conforme execução informada.
- Swagger: 31 operações identificadas, esquema Bearer JWT, 401 sem token e consultas autenticadas aprovadas. A fila vazia retornou `[]`.

A regressão de 30/11/2026 foi executada com o SQL Server local; os testes manuais Docker são evidências complementares e não integram a contagem de 203.

## 28. Informações acadêmicas

- Projeto: DevTask.
- Curso: Análise e Desenvolvimento de Sistemas.
- Período: 2º período.
- Desenvolvedor: Murilo Pussa de Lima Filho.
- Ano: 2026.
- Repositório: https://github.com/pussadev/DevTask

---

DevTask — Documentação técnica de testes e qualidade de software.
