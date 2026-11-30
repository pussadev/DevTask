
import {
  Search,
  Binary,
  CheckCircle2,
} from 'lucide-react'

import type {
  AlgoritmoBusca,
} from '../../hooks/useBusca'

interface AlgoritmoCardProps {
  algoritmo: AlgoritmoBusca
  selecionado: boolean
  bloqueado: boolean
  onSelecionar: (algoritmo: AlgoritmoBusca) => void
}

export function AlgoritmoCard({
  algoritmo,
  selecionado,
  bloqueado,
  onSelecionar,
}: AlgoritmoCardProps) {
  const linear = algoritmo === 'LINEAR'

  const Icone = linear ? Search : Binary

  return (
    <button
      type="button"
      aria-pressed={selecionado}
      disabled={bloqueado}
      onClick={() => onSelecionar(algoritmo)}
      className={`
        relative w-full rounded-xl border
        bg-surface p-5 text-left
        transition-colors
        disabled:opacity-50
        ${
          selecionado
            ? 'border-primary ring-1 ring-primary/30'
            : 'border-border hover:border-primary/40'
        }
      `}
    >
      <div className="flex items-start justify-between gap-3">
        <div
          className={`
            rounded-xl p-3
            ${
              linear
                ? 'bg-blue-500/10 text-blue-400'
                : 'bg-violet-500/10 text-violet-400'
            }
          `}
        >
          <Icone size={24} aria-hidden="true" />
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
        {linear ? 'Busca linear' : 'Busca binária'}
      </h2>

      <p className="mt-2 text-sm leading-relaxed text-muted">
        {linear
          ? 'Percorre as tarefas procurando correspondências no título.'
          : 'Divide uma coleção ordenada para localizar um identificador.'}
      </p>

      <div className="mt-5 border-t border-border pt-4">
        <p className="text-xs text-muted">
          Complexidade no pior caso
        </p>

        <p
          className={`
            mt-1 font-mono text-xl font-bold
            ${
              linear
                ? 'text-blue-400'
                : 'text-violet-400'
            }
          `}
        >
          {linear ? 'O(n)' : 'O(log n)'}
        </p>
      </div>
    </button>
  )
}
