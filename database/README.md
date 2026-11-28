# DevTask — Banco de Dados

## Tecnologias

- Microsoft SQL Server 2025 Express
- SQL Server Management Studio (SSMS)
- Transact-SQL (T-SQL)

## Estrutura implementada

- Usuario
- Categoria
- Tecnologia
- Meta
- Tarefa
- MetaTecnologia

## Objetos complementares

- Function: fn_progresso
- Trigger: tr_progresso
- Stored Procedure: sp_relatorio
- Index: IX_Tarefa_Meta_Status

## Regras de negócio

- Cálculo automático do progresso das metas.
- Atualização do progresso após alterações nas tarefas.
- Relacionamento N:N entre metas e tecnologias.
- Exclusão em cascata das tarefas e dos relacionamentos de uma meta.
- Geração de relatórios por usuário.

## Testes realizados

Data: 25/11/2026.

| Teste | Resultado |
|---|---|
| Criação das tabelas | Aprovado |
| Chaves estrangeiras | Aprovado |
| Function | Aprovado |
| Trigger de inserção | Aprovado |
| Trigger de atualização | Aprovado |
| Stored Procedure | Aprovado |
| Criação do índice | Aprovado |
| Consultas com JOIN | Aprovado |
| Funções de agregação | Aprovado |
| Exclusão em cascata | Aprovado |
| Restrição UNIQUE | Aprovado |
| Restrição CHECK | Aprovado |
| Restrição NOT NULL | Aprovado |
| Restrição FOREIGN KEY | Aprovado |
| Restauração com ROLLBACK | Aprovado |

## Execução

1. Abrir o SQL Server Management Studio.
2. Criar um banco de dados chamado DevTask.
3. Selecionar o banco criado.
4. Executar o arquivo scripts.sql em uma base nova e vazia.

## Observações

Os registros iniciais são fictícios e destinados à validação do banco de dados. Os hashes de senha são marcadores de teste e não permitem autenticação real.

O desempenho do índice ainda não foi avaliado por benchmark.

## Documentação e modelagem

Os modelos do banco de dados foram desenvolvidos utilizando a ferramenta DER Fácil, disponibilizada pelo professor da disciplina.

- [Modelo conceitual](modelo-conceitual.pdf)
- [Modelo lógico](modelo-logico.pdf)
- [Dicionário de dados](dicionario-de-dados.csv)
- [Modelo físico e implementação SQL](scripts.sql)

Os arquivos JSON preservam os modelos editáveis, enquanto os arquivos JPG e PDF permitem sua visualização.

## Integridade referencial

| Chave estrangeira | Referência | Exclusão em cascata |
|---|---|---|
| Meta.usuario_id | Usuario.id | Não |
| Meta.categoria_id | Categoria.id | Não |
| Tarefa.meta_id | Meta.id | Sim |
| MetaTecnologia.meta_id | Meta.id | Sim |
| MetaTecnologia.tecnologia_id | Tecnologia.id | Não |

## Observações sobre a modelagem

O script scripts.sql constitui a referência oficial da implementação física do banco de dados.

O SQL gerado pelo DER Fácil não apresentou todas as restrições configuradas no modelo lógico. As restrições de exclusão em cascata e as automações estão implementadas no script oficial.

As referências inversas apresentadas no dicionário exportado devem ser interpretadas conforme a tabela de integridade referencial acima.