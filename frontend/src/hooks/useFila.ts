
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

export function useFila() {
  const { usuario } = useAuth()
  const queryClient = useQueryClient()

  const usuarioId = usuario?.id

  const filaQuery = useQuery({
    queryKey: ['fila', usuarioId],
    queryFn: () => tarefaService.listarFila(),
    enabled: Boolean(usuario),
  })

  const metasQuery = useQuery({
    queryKey: ['metas', usuarioId],
    queryFn: () => metaService.listar(),
    enabled: Boolean(usuario),
  })

  const fila = filaQuery.data ?? []

  const proximaQuery = useQuery({
    queryKey: ['fila', usuarioId, 'proxima'],

    queryFn: () =>
      tarefaService.consultarProxima(),

    enabled:
      Boolean(usuario) &&
      fila.length > 0 &&
      !filaQuery.isError,

    retry: false,
  })

  const concluirMutation = useMutation({
    mutationFn: () =>
      tarefaService.concluirProxima(),

    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({
          queryKey: ['fila', usuarioId],
        }),

        queryClient.invalidateQueries({
          queryKey: ['tarefas', usuarioId],
        }),

        queryClient.invalidateQueries({
          queryKey: ['metas', usuarioId],
        }),
      ])

      toast.success(
        'Próxima tarefa concluída com sucesso!',
      )
    },

    onError: async (error) => {
      toast.error(getApiError(error))

      await queryClient.invalidateQueries({
        queryKey: ['fila', usuarioId],
      })
    },
  })

  async function atualizarLista() {
    const resultado = await filaQuery.refetch()

    await metasQuery.refetch()

    if (resultado.data?.length) {
      await proximaQuery.refetch()
    }
  }

  return {
    fila,

    metas: metasQuery.data ?? [],

    proxima:
      fila.length > 0
        ? proximaQuery.data ?? null
        : null,

    carregando:
      filaQuery.isPending ||
      metasQuery.isPending,

    carregandoProxima:
      fila.length > 0 &&
      proximaQuery.isPending,

    atualizando:
      filaQuery.isFetching ||
      metasQuery.isFetching ||
      proximaQuery.isFetching,

    erro:
      filaQuery.error ??
      metasQuery.error,

    erroProxima:
      fila.length > 0
        ? proximaQuery.error
        : null,

    atualizarLista,

    concluirProxima:
      concluirMutation.mutateAsync,

    concluindo:
      concluirMutation.isPending,
  }
}
