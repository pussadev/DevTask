# DevTask — Benchmark de mercado e modelo de negócio

**Projeto Integrador:** Análise e Desenvolvimento de Sistemas — 2º período

**Autor:** Murilo Pussa de Lima Filho

**Data:** 30/11/2026

## 1. Contexto e objetivo

O DevTask é uma aplicação web de organização de estudos de programação. O produto acadêmico permite cadastrar metas vinculadas a categorias e tecnologias, decompor objetivos em tarefas com prazos, acompanhar indicadores de progresso e consultar atividades por meio de estruturas de dados e algoritmos.

Este documento apresenta uma hipótese de negócio para uma futura oferta comercial. O sistema atual é um protótipo funcional executado localmente; não existe assinatura comercial, cobrança, operação pública ou receita comprovada.

## 2. Público-alvo e problema

O segmento primário é formado por estudantes brasileiros de ADS, Ciência da Computação, Engenharia de Software, cursos técnicos e programação autodidata. Programadores iniciantes em transição de carreira constituem um segmento complementar.

A hipótese de problema é a dificuldade de transformar objetivos amplos de aprendizagem em atividades organizadas por tecnologia, prazo e prioridade, acompanhando a evolução dos estudos sem configurar ferramentas genéricas do zero. A frequência e a intensidade desse problema ainda precisam ser investigadas junto ao mercado.

## 3. Benchmark de mercado

A comparação exploratória utiliza informações públicas dos fornecedores, consultadas em 30/11/2026. Não constitui teste prático exaustivo de cada produto nem levantamento de participação de mercado.

| Plataforma | Foco e capacidades divulgadas | Plano de referência | Oportunidade de posicionamento do DevTask |
|---|---|---|---|
| Notion [1–2] | Organização flexível de informações, projetos e bases de dados | Free; Plus US$ 10 por membro/mês na referência exibida; Education gratuito para elegíveis | Estrutura de estudos pronta para uso, sem configuração manual complexa |
| Todoist [3] | Tarefas, projetos, filtros e lembretes | Beginner gratuito; Pro US$ 5/mês no anual (US$ 60/ano), ou US$ 7 mensal | Associar objetivos a tecnologias e progresso de aprendizagem |
| Trello [4] | Quadros, cartões, prazos e colaboração | Free; Standard US$ 5 por usuário/mês no anual, ou US$ 6 mensal | Priorizar acompanhamento individual por meta e tecnologia |
| roadmap.sh [5–6] | Trilhas de aprendizagem por carreira e habilidade; recursos de planejamento e IA | Conteúdo público e Free; Pro com preço individual não confirmado; Team US$ 10 por membro/mês no anual, mínimo de três | Complementar trilhas de aprendizagem com metas e tarefas personalizadas |

Preços em dólares são referências das páginas consultadas e podem variar conforme país, impostos, período e cobrança. O Notion Education é uma ameaça competitiva importante por oferecer recursos gratuitamente a estudantes elegíveis. O roadmap.sh também oferece recursos de planejamento e progresso; portanto, não é correto atribuir exclusividade dessas capacidades ao DevTask.

## 4. Proposta de valor e diferenciação

**Organize seus estudos. Evolua seu código.**

O DevTask pretende reduzir a configuração necessária para planejar estudos de programação, combinando metas pessoais, tarefas, tecnologias, prioridades e progresso em uma interface especializada.

Diferenciais de posicionamento:

- Planejamento de aprendizagem orientado a categorias e tecnologias de desenvolvimento.
- Progresso calculado automaticamente a partir das tarefas concluídas.
- Fila FIFO para visualização e conclusão sequencial das atividades elegíveis.
- Experiência educacional com busca linear, busca binária, Bubble Sort e Merge Sort.
- Interface responsiva, central de ajuda e acesso pelo navegador.
- Proposta comercial acessível em reais, sem retirar as funções essenciais do plano gratuito.

Esses elementos formam uma combinação de posicionamento, não evidência de exclusividade técnica, superioridade ou vantagem competitiva sustentável.

## 5. Monetização proposta

Modelo pretendido: Freemium SaaS (software como serviço).

| DevTask Free — R$ 0 | DevTask Premium — R$ 9,90/mês |
|---|---|
| Metas e tarefas | Todas as funções do Free |
| Associação de tecnologias disponíveis às metas | Relatórios avançados e exportação |
| Dashboard de progresso | Integração com calendário |
| Fila de estudos | Lembretes personalizados |
| Busca e ordenação | Modelos de planos de estudo |
| Central de ajuda | Recursos adicionais sujeitos à validação |

O conjunto Free corresponde às capacidades atuais do protótipo; a oferta SaaS e as capacidades Premium são futuras. O preço escolhido é uma hipótese voltada à acessibilidade do público estudantil brasileiro. Não foi realizada pesquisa de disposição a pagar. Parcerias institucionais podem ser exploradas posteriormente, sem receita presumida.

## 6. Simulação financeira

Premissas ilustrativas: mensalidade de R$ 9,90 e custo fixo mensal hipotético de R$ 200. Os custos não foram cotados.

| Cenário | Usuários ativos | Conversão | Assinantes | Receita mensal bruta | Saldo simplificado |
|---|---:|---:|---:|---:|---:|
| Conservador | 200 | 2% | 4 | R$ 39,60 | -R$ 160,40 |
| Referência | 1.000 | 5% | 50 | R$ 495,00 | R$ 295,00 |
| Expansão | 2.000 | 8% | 160 | R$ 1.584,00 | R$ 1.384,00 |

Receita mensal = assinantes pagantes × mensalidade. Saldo simplificado = receita bruta − custo fixo hipotético.

No cenário de referência, a receita anual seria R$ 5.940,00 se a base pagante permanecesse constante durante doze meses. Para cobrir apenas os R$ 200 de custo fixo seriam necessários 21 assinantes, equivalentes a 420 usuários ativos com conversão de 5%.

Esses cálculos não são previsão de faturamento ou lucro. Excluem impostos, adquirência, suporte, trabalho do desenvolvedor, aquisição de clientes, cancelamentos, inadimplência e custos variáveis. O custo real tende a mudar com a escala.

## 7. Business Model Canvas

| Bloco | Proposta |
|---|---|
| Segmentos de clientes | Estudantes de tecnologia, autodidatas e iniciantes |
| Proposta de valor | Organizar estudos de programação e tornar o progresso visível |
| Canais | Comunidades dev, GitHub, LinkedIn, redes sociais, instituições de ensino |
| Relacionamento | Autoatendimento, ajuda integrada, suporte e coleta de feedback |
| Fontes de receita | Assinatura Premium; possíveis parcerias educacionais futuras |
| Recursos principais | Código, infraestrutura, banco de dados e conhecimento técnico |
| Atividades principais | Desenvolvimento, manutenção, segurança, operação e suporte |
| Parcerias principais | Instituições de ensino, comunidades e provedores de infraestrutura; ainda não firmadas |
| Estrutura de custos | Hospedagem, domínio, backups, monitoramento, manutenção, divulgação e pagamentos |

## 8. Coerência com a arquitetura

| Decisão existente | Relação com a proposta comercial |
|---|---|
| Monólito em Spring Boot | Reduz a complexidade inicial de implantação e manutenção por um desenvolvedor |
| React, TypeScript e Vite | Permitem interface web distribuída pelo navegador, com carregamento sob demanda |
| SQL Server Express | Edição sem custo de licença inicial, sujeita a limites técnicos e termos aplicáveis |
| Docker Compose | Padroniza a execução local e facilita reproduzir o ambiente |
| REST e JWT | Oferecem base de integração e identificação de usuários, sem implementar assinaturas |
| TanStack Query | Cache e feedback assíncrono para a experiência de uso |

Os testes locais da arquitetura registraram 100 usuários virtuais em quatro endpoints GET autenticados, p95 agregado de 13,35 ms e 0% de falhas HTTP no cenário de 100 VUs. Esses resultados não garantem capacidade comercial: houve uma única conta de teste, conjunto de dados pequeno e ausência de carga de escrita e pagamento. Ver [METRICAS.md](METRICAS.md) e [ARQUITETURA.md](ARQUITETURA.md).

A futura oferta exige hospedagem pública segura, HTTPS, gestão de segredos, backups com restauração testada, monitoramento, políticas de privacidade, adequação à LGPD, gestão de assinatura e autorização por plano no servidor. Integrações de pagamento devem evitar armazenamento direto de dados de cartão. A disponibilidade mensal ainda não foi demonstrada.

## 9. Validação comercial e riscos

A avaliação inicial de interface contou com dois usuários externos e autoavaliação do desenvolvedor. Não foi uma pesquisa de mercado nem validação de preço; a central de ajuda foi reavaliada apenas pelo desenvolvedor. Ver [IHM.md](IHM.md).

Próximos passos propostos:

1. Entrevistar estudantes para validar frequência do problema e alternativas atuais.
2. Testar protótipo com público mais amplo, medindo conclusão independente, retenção e percepção de utilidade.
3. Investigar disposição a pagar e comparar diferentes preços, sem cobrar antes de estabelecer as condições de oferta.
4. Cotar infraestrutura e serviços de pagamento; estimar custo por usuário e margem de contribuição.
5. Desenvolver as funções Premium apenas após validar demanda e viabilidade.

Riscos principais: concorrentes gratuitos, baixa conversão, abandono após o semestre, dependência de um único desenvolvedor, custo de operação, limites da edição Express e exigências de segurança e privacidade. Recomenda-se também pesquisar disponibilidade de marca, domínio e possíveis produtos homônimos antes de comercializar o nome DevTask.

## 10. Conclusão

O DevTask apresenta uma proposta acadêmica coerente com o público de estudantes de programação e com sua arquitetura atual. A especialização e a simplicidade de uso são hipóteses de diferenciação. O freemium preserva o acesso às funções essenciais e permite investigar receitas futuras, mas a viabilidade comercial depende de evidências de demanda, retenção, preço e custo operacional.

## Referências oficiais

Consultadas em 30/11/2026.

1. Notion. Plans and pricing. https://www.notion.com/pricing
2. Notion. Educação para estudantes e professores. https://www.notion.com/pt/help/notion-for-education
3. Todoist. Plans and pricing. https://www.todoist.com/pricing
4. Trello. Teamwork That Feels Like Magic (planos e recursos). https://trello.com/en/magic
5. roadmap.sh. Developer Roadmaps. https://roadmap.sh/roadmaps/
6. roadmap.sh. Premium Features. https://roadmap.sh/premium
