# DevTask — Métricas e atributos de qualidade

Data das medições: 30/11/2026. Base técnica: main `bf64500`. Ambiente local: AMD Ryzen 5 5600G (6 núcleos, 12 threads), RAM física reportada de 15,38 GB; Docker com limite reportado de 7,448 GiB por serviço na amostra (não somar os limites). Backend Java 21/Spring Boot 4.2.0, SQL Server 2025 Express e HikariCP com máximo de 10 conexões. Os testes de carga utilizaram o ambiente Docker; os testes Java instrumentados utilizaram o SQL Server local, separado do Docker.

## 1. Resumo das metas

| Atributo | Meta proposta | Resultado | Situação |
|---|---|---|---|
| Escalabilidade | 100 usuários simultâneos | 100 VUs durante 60 s de carga programada | Atingida no cenário de leitura testado |
| Disponibilidade | 99,5% mensal após implantação | Recuperação em 9,72 s | Recuperação aprovada; meta mensal não medida |
| Desempenho | p95 ≤ 500 ms nas consultas comuns | 13,35 ms com 100 VUs | Atingida no cenário testado |
| Manutenibilidade | 70% de cobertura de linhas nas regras críticas | 97,03% | Meta de cobertura atingida |

## 2. Escalabilidade e desempenho — Grafana k6

Script: [`tests/performance/devtask-load.js`](../tests/performance/devtask-load.js). Ferramenta: Grafana k6 2.4.0, executado em container na rede `devtask_devtask_network`. Após um smoke test bem-sucedido (4 GETs, HTTP 200), foram executados cinco cenários sucessivos com 1, 10, 25, 50 e 100 usuários virtuais (VUs). A autenticação foi realizada antes da carga; os VUs reutilizaram o JWT de uma conta de demonstração. Cada iteração executou quatro GETs sequenciais, seguidos de pausa de 1 s:

- `/api/usuarios/me`
- `/api/metas`
- `/api/tarefas`
- `/api/tarefas/fila`

A base da conta de demonstração tinha 4 metas, 11 tarefas e 4 itens na fila no smoke test. Os critérios do script são p95 ≤ 500 ms global e por endpoint, taxa de falha < 1%, checks > 99% e taxa de erros HTTP 5xx igual a zero. Os checks verificam HTTP 200, não a correção integral do conteúdo retornado.

### 2.1 Resultados por cenário

| VUs | Duração programada | Requisições | Iterações | Req/s | Média (ms) | p95 (ms) | Falhas | Evidência |
|---:|---:|---:|---:|---:|---:|---:|---:|---|
| 1 | 30 s | 116 | 29 | 3,78 | 14,00 | 29,49 | 0% | [Log](metricas/k6-1-vus.txt) |
| 10 | 30 s | 1.160 | 290 | 38,29 | 10,09 | 25,44 | 0% | [Log](metricas/k6-10-vus.txt) |
| 25 | 30 s | 2.964 | 741 | 95,71 | 7,65 | 18,11 | 0% | [Log](metricas/k6-25-vus.txt) |
| 50 | 30 s | 5.900 | 1.475 | 190,37 | 7,57 | 20,40 | 0% | [Log](metricas/k6-50-vus.txt) |
| 100 | 60 s | 23.556 | 5.889 | 386,93 | 6,65 | 13,35 | 0% | [Log](metricas/k6-100-vus.txt) |
| Total | 180 s programados | 33.696 | 8.424 | — | — | — | 0% | — |

Todos os cinco cenários encerraram com código 0, 100% de checks aprovados e zero erros 5xx. A vazão é a reportada pelo k6, que considera o tempo efetivo de execução. Não se calculou um p95 agregado a partir dos percentis individuais.

### 2.2 Latência p95 por endpoint (ms)

| Endpoint | 1 VU | 10 VUs | 25 VUs | 50 VUs | 100 VUs |
|---|---:|---:|---:|---:|---:|
| `/api/metas` | 34,86 | 31,56 | 30,87 | 30,34 | 17,02 |
| `/api/tarefas` | 18,53 | 21,92 | 18,79 | 20,04 | 12,04 |
| `/api/tarefas/fila` | 19,15 | 19,02 | 12,81 | 14,51 | 9,65 |
| `/api/usuarios/me` | 23,25 | 23,07 | 14,42 | 17,45 | 9,03 |

No cenário de 100 VUs: mínimo 2,12 ms, mediana 4,16 ms, p99 56,29 ms, máximo 259,07 ms e nenhuma iteração interrompida. O p95 global de 13,35 ms ficou 97,33% abaixo do limite de 500 ms. O p95 indica que aproximadamente 95% das durações observadas ficaram até esse valor.

### 2.3 Interpretação e limites

O resultado demonstra capacidade para o cenário local de leitura com 100 VUs, não 100 contas distintas. Não foram avaliados login sob carga, escrita concorrente, tráfego externo, renderização do frontend, base de grande volume, teste prolongado ou escalabilidade horizontal. A redução de latência nos cenários sucessivos pode refletir aquecimento da JVM, JIT e reaproveitamento de conexões; essas hipóteses não foram isoladas. A capacidade máxima do sistema não foi determinada.

Para reproduzir, iniciar o Compose com a configuração local, autenticar uma conta de teste e disponibilizar o JWT na variável de ambiente `DEVTASK_TOKEN` sem imprimi-lo. Na raiz do repositório, executar o exemplo PowerShell abaixo (100 VUs); ajustar VUs e duração para os demais cenários. A imagem foi fixada por digest para a execução original.

```powershell
$script = (Resolve-Path tests/performance/devtask-load.js).Path
$imagem = 'grafana/k6@sha256:3d8e5c7f1d53ec59408c2ffbd9943602a0985ffcbd4a2430ec00f3ffca89796e'
docker run --rm --network devtask_devtask_network `
  -e DEVTASK_TOKEN -e DEVTASK_VUS=100 -e DEVTASK_DURATION=60s `
  --mount "type=bind,source=$script,target=/scripts/load.js,readonly" `
  $imagem run --no-color /scripts/load.js
Remove-Item Env:DEVTASK_TOKEN -ErrorAction SilentlyContinue
```

## 3. Disponibilidade — recuperação controlada

Em 30/11/2026 às 18:34 (horário local), foi executado `docker compose --env-file .env.docker restart backend`, mantendo o SQL Server em funcionamento. Um cronômetro mediu o intervalo desde o comando até o primeiro HTTP 200 observado em `/v3/api-docs`. O limite experimental escolhido foi 120 s.

| Indicador | Resultado |
|---|---|
| Consulta autenticada antes | 4 metas |
| Última tentativa sem resposta HTTP | 7,98 s (curl 000) |
| Primeiro HTTP 200 observado | 9,72 s |
| Consulta autenticada depois | 4 metas |
| Comparação dos IDs | Preservados |
| SQL Server | Healthy |
| db-init | Exited (0) |

Evidência: [recuperacao.txt](metricas/recuperacao.txt). O teste foi aprovado. O tempo inclui o comando de reinício e o intervalo de sondagem; não é medição exata de indisponibilidade contínua. A comparação de IDs não é uma auditoria integral dos dados nem teste de restauração de backup. Não foi simulada falha do banco, do host ou da rede.

A meta de 99,5% mensal permanece futura: em um mês de 30 dias corresponde a até 3 h 36 min de indisponibilidade. Sua validação requer monitoramento prolongado de operações representativas após implantação, com definição da janela e critérios de disponibilidade.

## 4. Manutenibilidade — JaCoCo

Java 21.0.13.1, Maven 3.10.2, JaCoCo 0.8.13. Foram executados 203 testes automatizados em 16 classes de teste, com zero falhas, erros ou testes ignorados. O Maven encerrou com código 0 em 25,717 s e o JaCoCo analisou 59 classes de produção. A primeira tentativa de `clean` falhou por impossibilidade de excluir um diretório de `target`; após limpeza manual, a execução instrumentada foi concluída.

### 4.1 Metodologia e resultados

O indicador principal é a cobertura de linhas dos pacotes `com.devtask.service`, `com.devtask.security` e `com.devtask.structures`, incluindo subpacotes. O escopo foi definido antes da medição. O percentual é a soma de linhas cobertas dividida pela soma de linhas executáveis, multiplicada por 100, sem média simples de percentuais por pacote.

| Escopo | Classes | Linhas cobertas | Não cobertas | Total | Cobertura |
|---|---:|---:|---:|---:|---:|
| Backend completo | 59 | 932 | 86 | 1.018 | 91,55% |
| Service | 10 | 342 | 15 | 357 | 95,80% |
| Security | 4 | 96 | 3 | 99 | 96,97% |
| Structures | 6 | 150 | 0 | 150 | 100% |
| Regras críticas | 20 | 588 | 18 | 606 | 97,03% |

A meta de 70% foi superada em 27,03 pontos percentuais. A cobertura de linhas não demonstra cobertura integral de branches, ausência de defeitos ou segurança completa. Não foram medidos testes automatizados ou cobertura do frontend. A compilação e o ESLint do frontend foram aprovados anteriormente; o build de 688 ms não é uma medição de latência da API.

Evidências: [resumo CSV](metricas/cobertura-resumo.csv) e [relatório CSV por classe](metricas/jacoco.csv). Os relatórios HTML/XML foram gerados localmente em `backend/target/site/jacoco/`, mas não são necessários no versionamento.

### 4.2 Reprodução

Com o SQL Server local de testes disponível e as variáveis `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `JWT_SECRET` configuradas de forma segura na sessão, executar na pasta `backend`:

```powershell
.\mvnw.cmd clean org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report
```

Se houver bloqueio da pasta `target`, fechar processos que a utilizem e realizar a limpeza manual antes de repetir sem `clean`. Não executar testes de integração contra dados de produção. A instrumentação foi feita via CLI, sem alteração do POM. O CSV contém os campos `LINE_COVERED` e `LINE_MISSED` utilizados no cálculo. Remover as credenciais temporárias após a execução.

## 5. Amostras de recursos (docker stats --no-stream)

| Momento | Serviço | CPU | Memória |
|---|---|---:|---:|
| Auditoria inicial, sem carga controlada | Backend | 0,13% | 371,6 MiB |
| Auditoria inicial, sem carga controlada | SQL Server | 1,16% | 696,4 MiB |
| Após os testes k6 | Backend | 0,14% | 516,1 MiB |
| Após os testes k6 | SQL Server | 1,05% | 998,5 MiB |

Memória combinada observada: 1.068 MiB (~1,04 GiB) inicialmente e 1.514,6 MiB (~1,48 GiB) após os testes. São amostras pontuais, não médias ou picos durante a carga. A API retornou HTTP 200 após os testes.

## 6. Pendências e conclusão

Três metas quantitativas foram atingidas no escopo experimental; a recuperação local foi aprovada, mas a disponibilidade mensal não foi medida. Para evolução, avaliar carga de escrita, maior volume de dados, duração prolongada, recursos durante a carga, cobertura de branches, testes de frontend, backup e restauração. A meta de usabilidade de 90% de sucesso em tarefas permanece pendente de avaliação real com usuários e iteração.

Consultar também [ARQUITETURA.md](ARQUITETURA.md) para decisões, diagramas e autoanálise.
