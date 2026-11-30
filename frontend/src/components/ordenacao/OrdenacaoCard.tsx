
import {
  ArrowDownUp,
  GitMerge,
  CheckCircle2,
} from 'lucide-react'

import type {
  AlgoritmoOrdenacao,
} from '../../hooks/useOrdenacao'

interface OrdenacaoCardProps {
  algoritmo: AlgoritmoOrdenacao
  selecionado: boolean
  bloqueado: boolean
  onSelecionar: (
    algoritmo: AlgoritmoOrdenacao,
  ) => void
}

export function OrdenacaoCard({
  algoritmo,
  selecionado,
  bloqueado,
  onSelecionar,
}: OrdenacaoCardProps) {
  const bubble = algoritmo === 'BUBBLE'

  const Icone = bubble
    ? ArrowDownUp
    : GitMerge

  return (
    <button
      type="button"
      aria-pressed={selecionado}
      disabled={bloqueado}
      onClick={() => onSelecionar(algoritmo)}
      className={`
        w-full rounded-xl border bg-surface
        p-5 text-left transition-colors
        disabled:opacity-50
        ${
          selecionado
            ? 'border-primary ring-1 ring-primary/30'
            : 'border-border hover:border-primary/40'
        }
      `}
    >
      <div className="flex items-start justify-between">
        <div
          className={`
            rounded-xl p-3
            ${
              bubble
                ? 'bg-blue-500/10 text-blue-400'
                : 'bg-violet-500/10 text-violet-400'
            }
          `}
        >
          <Icone
            size={24}
            aria-hidden="true"
          />
        </div>

        {selecionado && (
          <CheckCircle2
            size={21}
            className="text-primary"
            aria-hidden="true"
          />
        )}
      </div>

      <h2 className="mt-4 text-lg font-semibold">
        {bubble ? 'Bubble Sort' : 'Merge Sort'}
      </h2>

      <p className="mt-2 text-sm leading-relaxed text-muted">
        {bubble
          ? 'Ordena tarefas por prazo crescente, utilizando comparações e trocas adjacentes.'
          : 'Ordena metas por prioridade e prazo, utilizando a estratégia de divisão e conquista.'}
      </p>

      <div className="mt-5 border-t border-border pt-4">
        <p className="text-xs text-muted">
          Complexidade no pior caso
        </p>

        <p
          className={`
            mt-1 font-mono text-xl font-bold
            ${
              bubble
                ? 'text-blue-400'
                : 'text-violet-400'
            }
          `}
        >
          {bubble ? 'O(n²)' : 'O(n log n)'}
        </p>
      </div>
    </button>
  )
}
