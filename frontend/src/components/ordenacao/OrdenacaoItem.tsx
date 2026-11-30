
import { Link } from 'react-router-dom'

import {
  CalendarDays,
  ArrowRight,
} from 'lucide-react'

import {
  formatarData,
  formatarPrioridade,
  corPrioridade,
} from '../../lib/formatters'

import type {
  Meta,
  Tarefa,
} from '../../types/api'

type OrdenacaoItemProps = {
  posicao: number
} & (
  | {
      tipo: 'TAREFA'
      tarefa: Tarefa
    }
  | {
      tipo: 'META'
      meta: Meta
    }
)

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

export function OrdenacaoItem(
  props: OrdenacaoItemProps,
) {
  const registro =
    props.tipo === 'TAREFA'
      ? props.tarefa
      : props.meta

  const metaId =
    props.tipo === 'TAREFA'
      ? props.tarefa.metaId
      : props.meta.id

  return (
    <article className="flex flex-wrap items-center gap-4 rounded-xl border border-border bg-surface p-4">
      <div className="flex size-11 shrink-0 items-center justify-center rounded-xl bg-primary/10 font-bold text-blue-400">
        {props.posicao}
      </div>

      <div className="min-w-0 flex-1">
        <p className="text-xs text-muted">
          ID: {registro.id}
        </p>

        <h3 className="mt-1 break-words font-semibold">
          {registro.titulo}
        </h3>

        <p className="mt-2 flex items-center gap-2 text-xs text-muted">
          <CalendarDays
            size={15}
            aria-hidden="true"
          />

          Prazo: {formatarData(registro.prazo)}
        </p>

        {props.tipo === 'META' && (
          <div className="mt-3">
            <div className="mb-1 flex justify-between text-xs text-muted">
              <span>Progresso</span>

              <span>
                {props.meta.progresso.toFixed(0)}%
              </span>
            </div>

            <div
              role="progressbar"
              aria-label="Progresso da meta"
              aria-valuenow={props.meta.progresso}
              aria-valuemin={0}
              aria-valuemax={100}
              className="h-2 overflow-hidden rounded-full bg-background"
            >
              <div
                className="h-full rounded-full bg-primary"
                style={{
                  width: `${props.meta.progresso}%`,
                }}
              />
            </div>
          </div>
        )}
      </div>

      <div className="flex flex-wrap items-center gap-3">
        {props.tipo === 'TAREFA' ? (
          <span
            className={`
              rounded-full px-3 py-1
              text-xs font-medium
              ${statusConfig[props.tarefa.status].classe}
            `}
          >
            {statusConfig[props.tarefa.status].texto}
          </span>
        ) : (
          <span
            className={`
              rounded-full px-3 py-1
              text-xs font-medium
              ${corPrioridade(props.meta.prioridade)}
            `}
          >
            {formatarPrioridade(props.meta.prioridade)}
          </span>
        )}

        <Link
          to={`/tarefas?metaId=${metaId}`}
          aria-label={`Ver tarefas relacionadas a ${registro.titulo}`}
          className="rounded-lg border border-border p-2 text-muted hover:text-foreground"
        >
          <ArrowRight
            size={17}
            aria-hidden="true"
          />
        </Link>
      </div>
    </article>
  )
}
