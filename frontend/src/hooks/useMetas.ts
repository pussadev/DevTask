
import {
  useMutation,
  useQuery,
  useQueryClient,
} from '@tanstack/react-query'

import { toast } from 'sonner'

import { useAuth } from './useAuth'
import { metaService } from '../services/meta.service'
import { catalogoService } from '../services/catalogo.service'
import { getApiError } from '../lib/api-error'

import type { MetaRequest } from '../types/api'

export function useMetas() {
  const { usuario } = useAuth()
  const queryClient = useQueryClient()

  const usuarioId = usuario?.id

  const metasQuery = useQuery({
    queryKey: ['metas', usuarioId],
    queryFn: () => metaService.listar(),
    enabled: Boolean(usuario),
  })

  const categoriasQuery = useQuery({
    queryKey: ['categorias', usuarioId],
    queryFn: () => catalogoService.listarCategorias(),
    enabled: Boolean(usuario),
  })

  const tecnologiasQuery = useQuery({
    queryKey: ['tecnologias', usuarioId],
    queryFn: () => catalogoService.listarTecnologias(),
    enabled: Boolean(usuario),
  })

  async function invalidarConsultas() {
    await Promise.all([
      queryClient.invalidateQueries({
        queryKey: ['metas', usuarioId],
      }),

      queryClient.invalidateQueries({
        queryKey: ['tarefas', usuarioId],
      }),

      queryClient.invalidateQueries({
        queryKey: ['fila', usuarioId],
      }),
    ])
  }

  const cadastrarMutation = useMutation({
    mutationFn: (dados: MetaRequest) =>
      metaService.cadastrar(dados),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Meta cadastrada com sucesso!')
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
      dados: MetaRequest
    }) => metaService.atualizar(id, dados),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Meta atualizada com sucesso!')
    },

    onError: (error) => {
      toast.error(getApiError(error))
    },
  })

  const excluirMutation = useMutation({
    mutationFn: (id: number) =>
      metaService.excluir(id),

    onSuccess: async () => {
      await invalidarConsultas()
      toast.success('Meta excluída com sucesso!')
    },

    onError: (error) => {
      toast.error(getApiError(error))
    },
  })

  return {
    metas: metasQuery.data ?? [],
    categorias: categoriasQuery.data ?? [],
    tecnologias: tecnologiasQuery.data ?? [],

    carregando: metasQuery.isPending,
    atualizando: metasQuery.isFetching,
    erro: metasQuery.error,

    carregandoCatalogos:
      categoriasQuery.isPending ||
      tecnologiasQuery.isPending,

    erroCatalogos:
      categoriasQuery.error ??
      tecnologiasQuery.error,

    atualizarLista: metasQuery.refetch,

    atualizarCatalogos: async () => {
      await Promise.all([
        categoriasQuery.refetch(),
        tecnologiasQuery.refetch(),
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
