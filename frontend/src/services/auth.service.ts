
import { api } from '../lib/api'

import type {
  CadastroRequest,
  LoginRequest,
  LoginResponse,
  Usuario,
} from '../types/api'

export const authService = {
  async login(
    dados: LoginRequest,
  ): Promise<LoginResponse> {
    const response = await api.post<LoginResponse>(
      '/auth/login',
      dados,
    )

    return response.data
  },

  async cadastrar(
    dados: CadastroRequest,
  ): Promise<Usuario> {
    const response = await api.post<Usuario>(
      '/usuarios',
      dados,
    )

    return response.data
  },

  async me(): Promise<Usuario> {
    const response = await api.get<Usuario>(
      '/usuarios/me',
    )

    return response.data
  },
}
