
import { useMutation } from '@tanstack/react-query'

import { tarefaService } from '../services/tarefa.service'
import { metaService } from '../services/meta.service'

import type { Tarefa, Meta } from '../types/api'

export type AlgoritmoOrdenacao =
  | 'BUBBLE'
  | 'MERGE'

type ResultadoOrdenacao =
  | {
      algoritmo: 'BUBBLE'
      tarefas: Tarefa[]
      duracaoMs: number
    }
  | {
      algoritmo: 'MERGE'
      metas: Meta[]
      duracaoMs: number
    }

export function useOrdenacao() {
  const ordenacaoMutation = useMutation({
    mutationFn: async (
      algoritmo: AlgoritmoOrdenacao,
    ): Promise<ResultadoOrdenacao> => {
      const inicio = performance.now()

      if (algoritmo === 'BUBBLE') {
        const tarefas =
          await tarefaService.listarOrdenadas()

        return {
          algoritmo: 'BUBBLE',
          tarefas,
          duracaoMs: performance.now() - inicio,
        }
      }

      const metas =
        await metaService.listarOrdenadas()

      return {
        algoritmo: 'MERGE',
        metas,
        duracaoMs: performance.now() - inicio,
      }
    },

    retry: false,
  })

  return {
    ordenar: ordenacaoMutation.mutateAsync,
    resultado: ordenacaoMutation.data,
    ordenando: ordenacaoMutation.isPending,
    erro: ordenacaoMutation.error,
    limpar: ordenacaoMutation.reset,
  }
}
