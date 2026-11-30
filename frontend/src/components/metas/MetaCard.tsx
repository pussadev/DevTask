
import {
  CalendarDays,
  Pencil,
  Trash2,
  ListTodo,
  CheckCircle2,
} from 'lucide-react'

import { Link } from 'react-router-dom'

import type { Meta } from '../../types/api'

import {
  formatarData,
  formatarPrioridade,
  corPrioridade,
} from '../../lib/formatters'

interface MetaCardProps {
  meta: Meta
  onEditar: (meta: Meta) => void
  onExcluir: (meta: Meta) => void
}

export function MetaCard({
  meta,
  onEditar,
  onExcluir,
}: MetaCardProps) {
  const concluida = meta.progresso >= 100

  return (
    <article className="flex h-full min-w-0 flex-col rounded-xl border border-border bg-surface p-5 transition-colors hover:border-primary/40">
      <div className="flex items-center justify-between gap-3">
        <span className="text-xs text-muted">
          {meta.categoria.nome}
        </span>

        <span
          className={`
            rounded-full px-2.5 py-1
            text-xs font-medium
            ${corPrioridade(meta.prioridade)}
          `}
        >
          {formatarPrioridade(meta.prioridade)}
        </span>
      </div>

      <h2 className="mt-4 break-words text-lg font-semibold">
        {meta.titulo}
      </h2>

      <div className="mt-3 flex flex-wrap gap-2">
        {meta.tecnologias.map((tecnologia) => (
          <span
            key={tecnologia.id}
            className="rounded-md bg-primary/10 px-2 py-1 text-xs text-blue-400"
          >
            {tecnologia.nome}
          </span>
        ))}

        {meta.tecnologias.length === 0 && (
          <span className="text-xs text-muted">
            Sem tecnologias vinculadas
          </span>
        )}
      </div>

      <div className="mt-auto pt-6">
        <div className="mb-2 flex items-center justify-between text-sm">
          <span className="text-muted">
            Progresso
          </span>

          <span className="font-semibold">
            {meta.progresso.toFixed(0)}%
          </span>
        </div>

        <div
          role="progressbar"
          aria-label={`Progresso de ${meta.titulo}`}
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={meta.progresso}
          className="h-2.5 overflow-hidden rounded-full bg-border"
        >
          <div
            className={`
              h-full rounded-full
              transition-all duration-500
              ${concluida
                ? 'bg-green-500'
                : 'bg-primary'}
            `}
            style={{
              width: `${meta.progresso}%`,
            }}
          />
        </div>

        <div className="mt-4 flex flex-wrap items-center justify-between gap-2 text-xs text-muted">
          <div className="flex items-center gap-2">
            <CalendarDays
              size={15}
              aria-hidden="true"
            />

            Prazo: {formatarData(meta.prazo)}
          </div>

          {concluida && (
            <span className="flex items-center gap-1 text-success">
              <CheckCircle2 size={15} />
              Concluída
            </span>
          )}
        </div>

        <div className="mt-5 flex items-center justify-between gap-2 border-t border-border pt-4">
          <Link
            to={`/tarefas?metaId=${meta.id}`}
            className="flex items-center gap-2 rounded-lg px-2 py-2 text-sm font-medium text-blue-400 hover:bg-primary/10"
          >
            <ListTodo size={17} aria-hidden="true" />
            Tarefas
          </Link>

          <div className="flex items-center gap-1">
            <button
              type="button"
              title="Editar meta"
              aria-label={`Editar ${meta.titulo}`}
              onClick={() => onEditar(meta)}
              className="rounded-lg p-2.5 text-muted hover:bg-surface-hover hover:text-foreground"
            >
              <Pencil size={17} />
            </button>

            <button
              type="button"
              title="Excluir meta"
              aria-label={`Excluir ${meta.titulo}`}
              onClick={() => onExcluir(meta)}
              className="rounded-lg p-2.5 text-red-400 hover:bg-red-500/10"
            >
              <Trash2 size={17} />
            </button>
          </div>
        </div>
      </div>
    </article>
  )
}
