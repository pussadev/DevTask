
import {
  CalendarDays,
  Clock3,
  ArrowRight,
} from 'lucide-react'

import {
  formatarData,
  formatarTempo,
} from '../../lib/formatters'

import type { Tarefa } from '../../types/api'

interface FilaItemProps {
  tarefa: Tarefa
  posicao: number
  nomeMeta: string
}

export function FilaItem({
  tarefa,
  posicao,
  nomeMeta,
}: FilaItemProps) {
  const primeira = posicao === 1

  return (
    <article
      className={`
        flex flex-wrap items-center gap-4
        rounded-xl border bg-surface p-4
        ${
          primeira
            ? 'border-primary/50'
            : 'border-border'
        }
      `}
    >
      <div
        className={`
          flex size-11 shrink-0
          items-center justify-center
          rounded-xl font-bold
          ${
            primeira
              ? 'bg-primary text-white'
              : 'bg-background text-muted'
          }
        `}
      >
        {posicao}
      </div>

      <div className="min-w-0 flex-1">
        <h3 className="break-words font-semibold">
          {tarefa.titulo}
        </h3>

        <p className="mt-1 break-words text-xs text-muted">
          {nomeMeta}
        </p>

        <div className="mt-3 flex flex-wrap gap-3 text-xs text-muted">
          <span className="flex items-center gap-1.5">
            <CalendarDays
              size={14}
              aria-hidden="true"
            />

            {formatarData(tarefa.prazo)}
          </span>

          <span className="flex items-center gap-1.5">
            <Clock3
              size={14}
              aria-hidden="true"
            />

            {formatarTempo(tarefa.minutos)}
          </span>
        </div>
      </div>

      <div className="flex items-center gap-2">
        {primeira ? (
          <span className="flex items-center gap-2 rounded-full bg-primary/10 px-3 py-1.5 text-xs font-medium text-blue-400">
            <ArrowRight
              size={14}
              aria-hidden="true"
            />

            Próxima
          </span>
        ) : (
          <span className="rounded-full bg-background px-3 py-1.5 text-xs text-muted">
            Aguardando
          </span>
        )}
      </div>
    </article>
  )
}
