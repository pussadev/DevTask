
import { api } from '../lib/api'

import type {
  Categoria,
  Tecnologia,
} from '../types/api'

export const catalogoService = {
  async listarCategorias(): Promise<Categoria[]> {
    const { data } = await api.get<Categoria[]>(
      '/categorias',
    )

    return data
  },

  async listarTecnologias(): Promise<Tecnologia[]> {
    const { data } = await api.get<Tecnologia[]>(
      '/tecnologias',
    )

    return data
  },
}
