
import { api } from '../lib/api'

import type {
  Tarefa,
  TarefaRequest,
} from '../types/api'

export const tarefaService = {
  async listar(): Promise<Tarefa[]> {
    const { data } = await api.get<Tarefa[]>('/tarefas')
    return data
  },

  async listarPorMeta(metaId: number): Promise<Tarefa[]> {
    const { data } = await api.get<Tarefa[]>(
      `/metas/${metaId}/tarefas`,
    )

    return data
  },

  async buscarPorId(id: number): Promise<Tarefa> {
    const { data } = await api.get<Tarefa>(
      `/tarefas/${id}`,
    )

    return data
  },

  async cadastrar(
    metaId: number,
    dados: TarefaRequest,
  ): Promise<Tarefa> {
    const { data } = await api.post<Tarefa>(
      `/metas/${metaId}/tarefas`,
      dados,
    )

    return data
  },

  async atualizar(
    id: number,
    dados: TarefaRequest,
  ): Promise<Tarefa> {
    const { data } = await api.put<Tarefa>(
      `/tarefas/${id}`,
      dados,
    )

    return data
  },

  async excluir(id: number): Promise<void> {
    await api.delete(`/tarefas/${id}`)
  },

  async listarOrdenadas(): Promise<Tarefa[]> {
    const { data } = await api.get<Tarefa[]>(
      '/tarefas/ordenadas',
    )

    return data
  },

  async buscarPorTitulo(titulo: string): Promise<Tarefa[]> {
    const { data } = await api.get<Tarefa[]>(
      '/tarefas/busca',
      { params: { titulo } },
    )

    return data
  },

  async buscarBinaria(id: number): Promise<Tarefa> {
    const { data } = await api.get<Tarefa>(
      `/tarefas/busca-binaria/${id}`,
    )

    return data
  },

  async listarFila(): Promise<Tarefa[]> {
    const { data } = await api.get<Tarefa[]>(
      '/tarefas/fila',
    )

    return data
  },

  async consultarProxima(): Promise<Tarefa> {
    const { data } = await api.get<Tarefa>(
      '/tarefas/fila/proxima',
    )

    return data
  },

  async concluirProxima(): Promise<Tarefa> {
    const { data } = await api.patch<Tarefa>(
      '/tarefas/fila/concluir',
    )

    return data
  },
}
