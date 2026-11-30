
import { useState } from 'react'

import {
  Search,
  ArrowDownUp,
} from 'lucide-react'

import { BuscaPage } from './BuscaPage'
import { OrdenacaoPage } from './OrdenacaoPage'

type Aba = 'BUSCA' | 'ORDENACAO'

export function AlgoritmosPage() {
  const [aba, setAba] =
    useState<Aba>('BUSCA')

  return (
    <div className="space-y-6">
      <nav
        aria-label="Seleção de algoritmos"
        className="grid grid-cols-2 gap-2 rounded-xl border border-border bg-surface p-2"
      >
        <button
          type="button"
          aria-pressed={aba === 'BUSCA'}
          onClick={() => setAba('BUSCA')}
          className={`
            flex items-center justify-center gap-2
            rounded-lg px-3 py-3 text-sm
            font-medium transition-colors
            ${
              aba === 'BUSCA'
                ? 'bg-primary text-white'
                : 'text-muted hover:bg-surface-hover'
            }
          `}
        >
          <Search
            size={18}
            aria-hidden="true"
          />

          Busca
        </button>

        <button
          type="button"
          aria-pressed={aba === 'ORDENACAO'}
          onClick={() => setAba('ORDENACAO')}
          className={`
            flex items-center justify-center gap-2
            rounded-lg px-3 py-3 text-sm
            font-medium transition-colors
            ${
              aba === 'ORDENACAO'
                ? 'bg-primary text-white'
                : 'text-muted hover:bg-surface-hover'
            }
          `}
        >
          <ArrowDownUp
            size={18}
            aria-hidden="true"
          />

          Ordenação
        </button>
      </nav>

      {aba === 'BUSCA' ? (
        <BuscaPage />
      ) : (
        <OrdenacaoPage />
      )}
    </div>
  )
}
