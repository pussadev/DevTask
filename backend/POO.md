# DevTask — Programação orientada a objetos

## Organização
O backend utiliza Java 21, Spring Boot 4.2.0, Maven, Spring MVC, Spring Data JPA e SQL Server. A separação em pacotes model, repository, service, interfaces, controller, dto, config, security, exception e structures organiza responsabilidades.

| Conceito | Evidência no projeto |
|---|---|
| Encapsulamento | Estado interno da Fila<T>, atributos privados e operações públicas |
| Abstração | ConsultaEstruturadaService<T> define o fluxo comum de consulta |
| Interface | ConsultaEstruturada<T> define o contrato listarOrdenados |
| Herança | MetaEstruturadaService e TarefaEstruturadaService estendem a classe abstrata |
| Polimorfismo | Cada serviço especializado implementa carregarDados e ordenarDados |
| Composição | Fila contém nós; serviços utilizam repositories e outros serviços |
| Generics | Fila<T>, ConsultaEstruturada<T> e algoritmos genéricos |

## Template Method
ConsultaEstruturadaService centraliza listarOrdenados: valida o identificador, carrega os dados e delega a ordenação. MetaEstruturadaService utiliza Merge Sort; TarefaEstruturadaService utiliza Bubble Sort. A especialização evita duplicar o fluxo comum.

## Fluxo de responsabilidades
```mermaid
flowchart LR
  C[Controller] --> S[Service]
  S --> R[Repository]
  R --> B[(SQL Server)]
  S --> A[Algoritmos e estruturas]
```

Controllers recebem requisições e retornam DTOs; services aplicam regras de negócio; repositories acessam os dados; entidades representam o modelo relacional. Spring injeta dependências e gerencia transações. DTOs delimitam os dados expostos pela API.

## Regras além do CRUD
- Autenticação JWT e hash BCrypt de senhas.
- Isolamento de metas e tarefas por proprietário.
- Validação de dados e tratamento de conflitos.
- Fila FIFO, busca e ordenação.
- Progresso automático das metas pela função e trigger SQL.

## Escolha do SGBD
SQL Server Express permite utilizar o modelo relacional, restrições, chaves estrangeiras, transações, índices, funções, triggers e procedures já desenvolvidos na disciplina de Banco de Dados. A escolha favorece integração com o projeto existente, não representa um benchmark comparativo.

## Evidências
203 testes aprovados em 16 classes em 30/11/2026; 31 operações documentadas no Swagger, das quais seis operações de escrita de catálogos são bloqueadas. Docker Compose validado com banco persistente.

## Limites
A documentação não substitui a demonstração do código e da aplicação. Não há medição de cobertura, testes de carga ou garantia de concorrência da fila. O Compose utilizado é próprio, pois o modelo original do professor não estava disponível.
