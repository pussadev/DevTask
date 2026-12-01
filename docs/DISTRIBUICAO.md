# DevTask — Distribuição acadêmica

## Pré-requisitos
Docker Desktop em execução, containers Linux x86-64, virtualização e memória suficientes para SQL Server. Navegador e PowerShell no Windows. Não é necessário instalar Java, Node.js ou SQL Server no host. O primeiro build exige internet. O Compose original permanece intacto; a extensão adiciona o frontend Nginx e utiliza `/api` na mesma origem. Portas 3000 e 8081 ficam restritas ao loopback.

## Iniciar
Na raiz, execute `INICIAR_DEVTASK.bat`. Se `.env.docker` não existir, o script gera segredos exclusivos da instalação, salvo se detectar um volume anterior. Nunca substitua o arquivo de um banco existente. Abra http://localhost:3000; Swagger: http://localhost:8081/swagger-ui.html. O teste inicial confere HTTP 200 do frontend e HTTP 401 de uma rota protegida; isso não substitui o teste funcional de login, CRUD e fila.

## Encerrar
Execute `ENCERRAR_DEVTASK.bat`. O volume permanece intacto. Nunca use `down -v` para encerrar normalmente.

## Entrega offline
1. Em uma máquina conectada, valide o build completo e execute `powershell -NoProfile -ExecutionPolicy Bypass -File scripts/exportar-offline.ps1`.
2. Após commit dos arquivos, exporte o código rastreado com `git archive --format=zip --output=DevTask-Codigo.zip HEAD`.
3. Copie ZIP e `devtask-images.tar` separadamente para um pendrive exFAT/NTFS com espaço suficiente (SQL Server pode tornar o TAR grande). Não copie segredos, volumes ou dados pessoais.
4. No PC de destino, extraia o ZIP e coloque o TAR na raiz. Com Docker Desktop iniciado, execute `INICIAR_DEVTASK.bat -Offline`. O script carrega as imagens e utiliza `--no-build --pull never`.
5. Crie uma conta fictícia pela interface, cadastre metas/tarefas e valide a demonstração. As imagens não transportam os dados de um volume. Os scripts SQL versionados inicializam o banco novo.

## Validação de entrega
- Login e cadastro; rota direta `/login` e atualização da página; dashboard; CRUD de meta/tarefa; conclusão FIFO; busca e ordenação; Swagger.
- Confirme que o backend e o banco permanecem funcionando e que o volume original não foi removido.
- Teste o pacote em outra máquina ou em ambiente isolado antes de depender dele na apresentação.

## Publicação
`frontend/vercel.json` habilita rotas SPA na Vercel. Configure `VITE_API_URL` com a URL HTTPS da API externa terminada em `/api`, e a origem exata do frontend em `APP_CORS_ALLOWED_ORIGIN` no backend. Alterar a variável Vite exige novo build. Nunca publique `.env.docker` ou chaves JWT. Vercel isoladamente não executa o Compose nem hospeda o SQL Server. Publicação completa exige host compatível, HTTPS, segredos, revisão de segurança e persistência/backup. Não exponha o banco local para a internet. O Compose desta distribuição é destinado à demonstração local, não à produção.

## Evidência e limites
Configuração preparada a partir do Compose e da documentação de 30/11/2026. Ainda requer build/teste no repositório atualizado e no Docker Desktop. A arquitetura documental original e os slides registram a topologia anterior, com frontend externo; após validação, documentar a extensão como evolução, sem atribuir os testes históricos à nova topologia.
