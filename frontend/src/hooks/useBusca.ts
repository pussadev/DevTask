
import { useMutation, useQuery } from '@tanstack/react-query'
import { isAxiosError } from 'axios'

import { useAuth } from './useAuth'
import { tarefaService } from '../services/tarefa.service'
import { metaService } from '../services/meta.service'

import type { Tarefa } from '../types/api'

export type AlgoritmoBusca = 'LINEAR' | 'BINARIA'

interface ParametrosBusca {
  algoritmo: AlgoritmoBusca
  termo: string
}

interface ResultadoBusca {
  algoritmo: AlgoritmoBusca
  termo: string
  tarefas: Tarefa[]
  duracaoMs: number
}

export function useBusca() {
  const { usuario } = useAuth()

  const tarefasQuery = useQuery({
    queryKey: ['tarefas', usuario?.id],
    queryFn: () => tarefaService.listar(),
    enabled: Boolean(usuario),
  })

  const metasQuery = useQuery({
    queryKey: ['metas', usuario?.id],
    queryFn: () => metaService.listar(),
    enabled: Boolean(usuario),
  })

  const buscaMutation = useMutation({
    mutationFn: async ({
      algoritmo,
      termo,
    }: ParametrosBusca): Promise<ResultadoBusca> => {
      const inicio = performance.now()

      let tarefas: Tarefa[] = []

      if (algoritmo === 'LINEAR') {
        tarefas = await tarefaService.buscarPorTitulo(termo)
      } else {
        try {
          const tarefa = await tarefaService.buscarBinaria(
            Number(termo),
          )

          tarefas = tarefa ? [tarefa] : []
        } catch (error) {
          if (
            !isAxiosError(error) ||
            error.response?.status !== 404
          ) {
            throw error
          }
        }
      }

      return {
        algoritmo,
        termo,
        tarefas,
        duracaoMs: performance.now() - inicio,
      }
    },

    retry: false,
  })

  return {
    tarefas: tarefasQuery.data ?? [],
    metas: metasQuery.data ?? [],

    carregandoTarefas: tarefasQuery.isPending,
    erroTarefas: tarefasQuery.error,

    buscar: buscaMutation.mutateAsync,
    resultado: buscaMutation.data,
    buscando: buscaMutation.isPending,
    erro: buscaMutation.error,
    limpar: buscaMutation.reset,
  }
}
