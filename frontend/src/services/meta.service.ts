
import { api } from '../lib/api'
import type { Meta, MetaRequest } from '../types/api'

export const metaService = {
  async listar(): Promise<Meta[]> {
    const { data } = await api.get<Meta[]>('/metas')
    return data
  },

  async buscarPorId(id: number): Promise<Meta> {
    const { data } = await api.get<Meta>(`/metas/${id}`)
    return data
  },

  async cadastrar(dados: MetaRequest): Promise<Meta> {
    const { data } = await api.post<Meta>('/metas', dados)
    return data
  },

  async atualizar(
    id: number,
    dados: MetaRequest,
  ): Promise<Meta> {
    const { data } = await api.put<Meta>(
      `/metas/${id}`,
      dados,
    )

    return data
  },

  async excluir(id: number): Promise<void> {
    await api.delete(`/metas/${id}`)
  },

  async listarOrdenadas(): Promise<Meta[]> {
    const { data } = await api.get<Meta[]>(
      '/metas/ordenadas',
    )

    return data
  },
}
