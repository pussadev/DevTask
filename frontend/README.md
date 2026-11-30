# DevTask — Frontend

Interface web responsiva para organização de estudos em programação. Consome a API REST do DevTask e não acessa o banco de dados diretamente.

## Stack

| Dependência | Versão instalada na validação | Finalidade |
| --- | --- | --- |
| React | 19.3.1 | Interface |
| TypeScript | 6.0.3 | Tipagem |
| Vite | 8.4.0 | Desenvolvimento e build |
| Tailwind CSS | 4.3.5 | Estilos |
| React Router | 7.18.7 | Navegação |
| TanStack Query | 5.108.4 | Consultas, cache e invalidação |
| Axios | 1.21.1 | HTTP |
| React Hook Form | 7.92.0 | Formulários |
| Zod | 4.6.7 | Validação |
| Recharts | 3.11.3 | Gráficos |
| Lucide React | 1.84.0 | Ícones |
| Sonner | 2.0.8 | Notificações |

O `package-lock.json` registra as versões resolvidas. Use `npm ci` para instalação reproduzível.

## Organização

```text
frontend/
  public/        favicon e recursos públicos
  src/
    components/  componentes reutilizáveis e de domínio
    contexts/    contexto de autenticação
    hooks/       consultas, mutações e lógica de interface
    layouts/     estruturas de páginas públicas e privadas
    lib/         cliente HTTP, sessão, cache e utilitários
    pages/       telas da aplicação
    routes/      navegação e proteção de rotas
    schemas/     validação de formulários
    services/    comunicação com a API
    types/       contratos TypeScript
    index.css    tema e estilos globais
```

## Rotas

| Rota | Acesso | Finalidade |
| --- | --- | --- |
| `/login` | Público | Autenticação |
| `/cadastro` | Público | Registro |
| `/dashboard` | Autenticado | Indicadores e gráficos |
| `/metas` | Autenticado | CRUD e filtros de metas |
| `/tarefas` | Autenticado | CRUD, filtros e conclusão de tarefas |
| `/fila` | Autenticado | Fila FIFO |
| `/busca` | Autenticado | Busca linear/binária e ordenação Bubble/Merge |
| `/perfil` | Autenticado | Dados da conta e sessão |

A raiz e rotas desconhecidas redirecionam ao dashboard, sujeito à proteção de autenticação. A rota de tarefas aceita o parâmetro `metaId` para filtrar por meta.

## Executar localmente

Ambiente validado: Node.js 26.13.1 e npm 11.20.0. Inicie primeiro o backend conforme o [guia Docker](../docs/DOCKER.md).

Na pasta `frontend`, usando PowerShell:

```powershell
npm.cmd ci
if (-not (Test-Path .env.local)) { Copy-Item .env.example .env.local }
npm.cmd run dev
```

Acesse http://localhost:3000. O arquivo `.env.local` deve conter:

```dotenv
VITE_API_URL=http://localhost:8081/api
```

Para backend nativo na porta 8080, ajuste a URL correspondente. Variáveis `VITE_` são públicas no bundle: nunca coloque senhas, chaves JWT ou credenciais nelas. A porta 3000 é usada para compatibilidade com o CORS configurado no backend.

## Scripts

| Comando | Finalidade |
| --- | --- |
| `npm.cmd run dev` | Servidor de desenvolvimento |
| `npm.cmd run build` | Verificação TypeScript e build em `dist/` |
| `npm.cmd run lint` | Análise estática ESLint |
| `npm.cmd run preview` | Prévia local do build |
| `npm.cmd audit` | Auditoria de dependências |

Encerre o servidor de desenvolvimento antes de iniciar o preview: ambos usam localhost:3000. O preview não é um servidor de produção. Alterações de URL da API exigem novo build para atualizar o bundle.

## Decisões técnicas

- Rotas carregadas sob demanda para dividir o JavaScript em chunks.
- TanStack Query para cache de consultas, atualização e invalidação após mutações.
- Formulários com React Hook Form e Zod; a API continua responsável pela validação e autorização definitivas.
- Autenticação JWT com controle de sessão no cliente; logout local não revoga o token no servidor.
- Componentes compartilhados, tema escuro, estados de carregamento, erro e vazio, diálogos de confirmação e navegação responsiva.
- As buscas, ordenações e a fila são executadas no backend; a interface apresenta os resultados retornados.

## Validação e limitações

Consulte [TESTES.md](TESTES.md) para evidências técnicas e roteiro de regressão. Não há suíte automatizada de testes de interface configurada no `package.json` atual. O perfil é somente leitura e o projeto é destinado à execução acadêmica local.
