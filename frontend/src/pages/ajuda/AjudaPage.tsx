import { Link } from 'react-router-dom'
import { CircleHelp, Target, ListTodo, ListOrdered, Search, ShieldCheck } from 'lucide-react'

const guias = [
  { titulo: 'Crie sua primeira meta', texto: 'Defina um objetivo de estudo, escolha uma categoria, informe um prazo e uma prioridade. Você também pode associar tecnologias.', rota: '/metas', acao: 'Ir para minhas metas', icone: Target },
  { titulo: 'Organize suas tarefas', texto: 'Divida a meta em atividades menores. Registre o prazo, o tempo de estudo e o status de cada tarefa. Marque as atividades finalizadas como concluídas.', rota: '/tarefas', acao: 'Ir para tarefas', icone: ListTodo },
  { titulo: 'Acompanhe seu progresso', texto: 'Consulte os indicadores no dashboard. O progresso de uma meta corresponde à proporção de tarefas concluídas em relação ao total de tarefas vinculadas. Sem tarefas, o progresso é zero.', rota: '/dashboard', acao: 'Ver dashboard', icone: Target },
  { titulo: 'Utilize a fila de estudos', texto: 'A fila FIFO apresenta as tarefas não concluídas pela ordem de criação, com desempate pelo identificador. Você pode concluir a próxima tarefa da fila.', rota: '/fila', acao: 'Ver fila de estudos', icone: ListOrdered },
]

const algoritmos = [
  { nome: 'Busca linear', texto: 'Percorre as tarefas para localizar títulos que contêm o texto informado, sem distinguir maiúsculas de minúsculas.' },
  { nome: 'Busca binária', texto: 'Procura uma tarefa pelo identificador em uma sequência ordenada por ID, reduzindo o intervalo de busca a cada comparação.' },
  { nome: 'Bubble Sort', texto: 'Compara elementos vizinhos para ordenar tarefas por prazo, com desempate pelo ID.' },
  { nome: 'Merge Sort', texto: 'Divide e combina sequências para ordenar metas por prioridade decrescente, prazo e ID.' },
]

const perguntas = [
  { pergunta: 'Qual prioridade devo escolher?', resposta: 'Use alta para objetivos mais importantes, média para objetivos intermediários e baixa para os menos urgentes. A fila FIFO segue a ordem de criação, não a prioridade.' },
  { pergunta: 'O que acontece ao excluir uma meta?', resposta: 'As tarefas vinculadas também são excluídas. Leia a confirmação antes de prosseguir: atualmente não existe opção de desfazer a exclusão.' },
  { pergunta: 'Por que meu progresso não mudou?', resposta: 'Confira se a tarefa está marcada como concluída e vinculada à meta correta. Se necessário, atualize os dados pelo dashboard.' },
  { pergunta: 'A ordenação modifica meus registros?', resposta: 'Não. A área de algoritmos apresenta resultados de consultas ordenadas, sem alterar permanentemente os registros.' },
  { pergunta: 'O que fazer se ocorrer um erro?', resposta: 'Leia a mensagem exibida, revise os campos e tente novamente. Se houver falha de conexão, verifique se o serviço está disponível.' },
]

export function AjudaPage() {
  return (
    <div className="min-w-0 space-y-6">
      <header className="space-y-2">
        <div className="flex items-center gap-3">
          <CircleHelp className="shrink-0 text-primary" size={28} aria-hidden="true" />
          <h1 className="text-2xl font-bold sm:text-3xl">Ajuda</h1>
        </div>
        <p className="text-sm leading-relaxed text-muted sm:text-base">Aprenda a utilizar o DevTask e organize seus estudos com mais autonomia.</p>
      </header>
      <section aria-labelledby="primeiros-passos" className="space-y-3">
        <h2 id="primeiros-passos" className="text-xl font-semibold">Primeiros passos</h2>
        <div className="grid gap-4 sm:grid-cols-2">
          {guias.map(({ titulo, texto, rota, acao, icone: Icon }, i) => (
            <article key={rota} className="flex min-w-0 flex-col gap-3 rounded-xl border border-border bg-surface p-4 sm:p-5">
              <div className="flex items-center gap-3">
                <Icon size={22} className="shrink-0 text-primary" aria-hidden="true" />
                <h3 className="font-semibold">{i + 1}. {titulo}</h3>
              </div>
              <p className="flex-1 text-sm leading-relaxed text-muted">{texto}</p>
              <Link to={rota} className="inline-flex min-h-11 items-center self-start rounded-lg px-3 text-sm font-medium text-blue-400 hover:bg-surface-hover">{acao}</Link>
            </article>
          ))}
        </div>
      </section>
      <section aria-labelledby="algoritmos-ajuda" className="space-y-4 rounded-xl border border-border bg-surface p-4 sm:p-5">
        <h2 id="algoritmos-ajuda" className="flex items-center gap-2 text-xl font-semibold"><Search size={22} className="shrink-0 text-primary" aria-hidden="true" />Busca e ordenação</h2>
        <div className="grid gap-4 sm:grid-cols-2">
          {algoritmos.map(({ nome, texto }) => (
            <div key={nome} className="min-w-0 rounded-lg border border-border p-3">
              <h3 className="mb-1 font-medium">{nome}</h3>
              <p className="text-sm leading-relaxed text-muted">{texto}</p>
            </div>
          ))}
        </div>
        <p className="text-sm leading-relaxed text-muted">Os tempos apresentados na interface incluem a comunicação com a API e o processamento da consulta, não apenas a execução isolada do algoritmo.</p>
        <Link to="/busca" className="inline-flex min-h-11 items-center rounded-lg px-3 text-sm font-medium text-blue-400 hover:bg-surface-hover">Experimentar algoritmos</Link>
      </section>
      <section aria-labelledby="perguntas-ajuda" className="space-y-3">
        <h2 id="perguntas-ajuda" className="text-xl font-semibold">Perguntas frequentes</h2>
        {perguntas.map(({ pergunta, resposta }) => (
          <details key={pergunta} className="rounded-xl border border-border bg-surface">
            <summary className="min-h-11 cursor-pointer rounded-xl p-4 font-medium">{pergunta}</summary>
            <p className="px-4 pb-4 text-sm leading-relaxed text-muted">{resposta}</p>
          </details>
        ))}
      </section>
      <section aria-labelledby="seguranca-ajuda" className="space-y-3 rounded-xl border border-border bg-surface p-4 sm:p-5">
        <h2 id="seguranca-ajuda" className="flex items-center gap-2 text-xl font-semibold"><ShieldCheck size={22} className="shrink-0 text-primary" aria-hidden="true" />Conta e segurança</h2>
        <p className="text-sm leading-relaxed text-muted">As áreas privadas exigem autenticação. Use uma senha exclusiva, não compartilhe suas credenciais e encerre a sessão ao utilizar dispositivos compartilhados. Se a sessão expirar, entre novamente.</p>
        <Link to="/perfil" className="inline-flex min-h-11 items-center rounded-lg px-3 text-sm font-medium text-blue-400 hover:bg-surface-hover">Acessar meu perfil</Link>
      </section>
    </div>
  )
}
