
import { Link } from 'react-router-dom'

import {
  CalendarDays,
  Clock3,
  Hash,
  ArrowRight,
} from 'lucide-react'

import {
  formatarData,
  formatarTempo,
} from '../../lib/formatters'

import type { Tarefa } from '../../types/api'

interface ResultadoBuscaCardProps {
  tarefa: Tarefa
  nomeMeta: string
}

const statusConfig = {
  PENDENTE: {
    texto: 'Pendente',
    classe: 'bg-amber-500/10 text-amber-400',
  },

  EM_ANDAMENTO: {
    texto: 'Em andamento',
    classe: 'bg-blue-500/10 text-blue-400',
  },

  CONCLUIDA: {
    texto: 'Concluída',
    classe: 'bg-green-500/10 text-green-400',
  },
}

export function ResultadoBuscaCard({
  tarefa,
  nomeMeta,
}: ResultadoBuscaCardProps) {
  const status = statusConfig[tarefa.status]

  return (
    <article className="rounded-xl border border-border bg-surface p-5">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <div className="flex items-center gap-1.5 text-xs text-muted">
            <Hash size={14} aria-hidden="true" />
            ID: {tarefa.id}
          </div>

          <h3 className="mt-2 break-words font-semibold">
            {tarefa.titulo}
          </h3>

          <p className="mt-1 text-sm text-muted">
            {nomeMeta}
          </p>
        </div>

        <span
          className={`
            rounded-full px-3 py-1
            text-xs font-medium
            ${status.classe}
          `}
        >
          {status.texto}
        </span>
      </div>

      <div className="mt-5 flex flex-wrap items-center justify-between gap-4 border-t border-border pt-4">
        <div className="flex flex-wrap gap-4 text-xs text-muted">
          <span className="flex items-center gap-2">
            <CalendarDays size={16} aria-hidden="true" />
            {formatarData(tarefa.prazo)}
          </span>

          <span className="flex items-center gap-2">
            <Clock3 size={16} aria-hidden="true" />
            {formatarTempo(tarefa.minutos)}
          </span>
        </div>

        <Link
          to={`/tarefas?metaId=${tarefa.metaId}`}
          className="inline-flex items-center gap-2 text-sm font-medium text-blue-400 hover:underline"
        >
          Ver tarefas da meta
          <ArrowRight size={16} aria-hidden="true" />
        </Link>
      </div>
    </article>
  )
}
