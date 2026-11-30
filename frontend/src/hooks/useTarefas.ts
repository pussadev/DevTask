
import {
  useMutation,
  useQuery,
  useQueryClient,
} from '@tanstack/react-query'

import { toast } from 'sonner'

import { useAuth } from './useAuth'
import { tarefaService } from '../services/tarefa.service'
import { metaService } from '../services/meta.service'
import { getApiError } from '../lib/api-error'

import type { TarefaRequest } from '../types/api'

export function useTarefas() {
  const { usuario } = useAuth()
  const queryClient = useQueryClient()

  const usuarioId = usuario?.id

  const tarefasQuery = useQuery({
    queryKey: ['tarefas', usuarioId],
    queryFn: () => tarefaService.listar(),
    enabled: Boolean(usuario),
  })

  const metasQuery = useQuery({
    queryKey: ['metas', usuarioId],
    queryFn: () => metaService.listar(),
    enabled: Boolean(usuario),
  })

  async function invalidarConsultas() {
    await Promise.all([
      queryClient.invalidateQueries({
        queryKey: ['tarefas', usuarioId],
      }),

      queryClient.invalidateQueries({
        queryKey: ['metas', usuarioId],
      }),

      queryClient.invalidateQueries({
        queryKey: ['fila', usuarioId],
      }),
    ])
  }

  const cadastrarMutation = useMutation({
    mutationFn: ({
      metaId,
      dados,
    }: {
      metaId: number
      dados: TarefaRequest
    }) => tarefaService.cadastrar(metaId, dados),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Tarefa cadastrada com sucesso!')
    },

    onError: (error) => {
      toast.error(getApiError(error))
    },
  })

  const atualizarMutation = useMutation({
    mutationFn: ({
      id,
      dados,
    }: {
      id: number
      dados: TarefaRequest
    }) => tarefaService.atualizar(id, dados),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Tarefa atualizada com sucesso!')
    },

    onError: (error) => {
      toast.error(getApiError(error))
    },
  })

  const excluirMutation = useMutation({
    mutationFn: (id: number) =>
      tarefaService.excluir(id),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Tarefa excluída com sucesso!')
    },

    onError: (error) => {
      toast.error(getApiError(error))
    },
  })

  return {
    tarefas: tarefasQuery.data ?? [],
    metas: metasQuery.data ?? [],

    carregando:
      tarefasQuery.isPending ||
      metasQuery.isPending,

    atualizando:
      tarefasQuery.isFetching ||
      metasQuery.isFetching,

    erro:
      tarefasQuery.error ??
      metasQuery.error,

    atualizarLista: async () => {
      await Promise.all([
        tarefasQuery.refetch(),
        metasQuery.refetch(),
      ])
    },

    cadastrar: cadastrarMutation.mutateAsync,
    atualizar: atualizarMutation.mutateAsync,
    excluir: excluirMutation.mutateAsync,

    salvando:
      cadastrarMutation.isPending ||
      atualizarMutation.isPending,

    excluindo: excluirMutation.isPending,
  }
}
