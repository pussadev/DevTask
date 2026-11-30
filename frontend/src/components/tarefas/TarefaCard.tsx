
import {
  CalendarDays,
  Clock3,
  Pencil,
  Trash2,
  Circle,
  CircleCheck,
  PlayCircle,
  Check,
} from 'lucide-react'

import { Button } from '../ui/Button'

import {
  formatarData,
  formatarTempo,
} from '../../lib/formatters'

import type { Tarefa } from '../../types/api'

interface TarefaCardProps {
  tarefa: Tarefa
  nomeMeta: string
  bloqueado: boolean
  onEditar: (tarefa: Tarefa) => void
  onExcluir: (tarefa: Tarefa) => void
  onConcluir: (tarefa: Tarefa) => void
}

const statusConfig = {
  PENDENTE: {
    texto: 'Pendente',
    cor: 'bg-amber-500/10 text-amber-400',
    icone: Circle,
  },

  EM_ANDAMENTO: {
    texto: 'Em andamento',
    cor: 'bg-blue-500/10 text-blue-400',
    icone: PlayCircle,
  },

  CONCLUIDA: {
    texto: 'Concluída',
    cor: 'bg-green-500/10 text-green-400',
    icone: CircleCheck,
  },
}

export function TarefaCard({
  tarefa,
  nomeMeta,
  bloqueado,
  onEditar,
  onExcluir,
  onConcluir,
}: TarefaCardProps) {
  const config = statusConfig[tarefa.status]
  const IconeStatus = config.icone

  const concluida =
    tarefa.status === 'CONCLUIDA'

  return (
    <article className="rounded-xl border border-border bg-surface p-5 transition-colors hover:border-primary/40">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="flex min-w-0 flex-1 items-start gap-3">
          <div
            className={`
              shrink-0 rounded-xl p-3
              ${config.cor}
            `}
          >
            <IconeStatus
              size={22}
              aria-hidden="true"
            />
          </div>

          <div className="min-w-0">
            <h2 className="break-words text-base font-semibold">
              {tarefa.titulo}
            </h2>

            <p className="mt-1 break-words text-sm text-muted">
              {nomeMeta}
            </p>

            <span
              className={`
                mt-3 inline-flex rounded-full
                px-2.5 py-1 text-xs font-medium
                ${config.cor}
              `}
            >
              {config.texto}
            </span>
          </div>
        </div>

        <div className="flex items-center gap-1">
          <button
            type="button"
            title="Editar tarefa"
            aria-label={`Editar ${tarefa.titulo}`}
            disabled={bloqueado}
            onClick={() => onEditar(tarefa)}
            className="rounded-lg p-2.5 text-muted hover:bg-surface-hover hover:text-foreground disabled:opacity-50"
          >
            <Pencil size={17} />
          </button>

          <button
            type="button"
            title="Excluir tarefa"
            aria-label={`Excluir ${tarefa.titulo}`}
            disabled={bloqueado}
            onClick={() => onExcluir(tarefa)}
            className="rounded-lg p-2.5 text-red-400 hover:bg-red-500/10 disabled:opacity-50"
          >
            <Trash2 size={17} />
          </button>
        </div>
      </div>

      <div className="mt-5 flex flex-wrap items-center justify-between gap-4 border-t border-border pt-4">
        <div className="flex flex-wrap gap-4 text-xs text-muted">
          <span className="flex items-center gap-2">
            <CalendarDays
              size={16}
              aria-hidden="true"
            />

            Prazo: {formatarData(tarefa.prazo)}
          </span>

          <span className="flex items-center gap-2">
            <Clock3
              size={16}
              aria-hidden="true"
            />

            {formatarTempo(tarefa.minutos)}
          </span>
        </div>

        {!concluida && (
          <Button
            variant="secondary"
            disabled={bloqueado}
            onClick={() => onConcluir(tarefa)}
          >
            <Check
              size={16}
              aria-hidden="true"
              className="text-green-400"
            />

            Concluir
          </Button>
        )}
      </div>
    </article>
  )
}
