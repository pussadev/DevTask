
import axios from 'axios'
import type { ApiError } from '../types/api'

export function getApiError(
  error: unknown,
): string {
  if (axios.isAxiosError<ApiError>(error)) {
    if (error.code === 'ECONNABORTED') {
      return 'O servidor demorou para responder. Tente novamente.'
    }

    if (!error.response) {
      return 'Não foi possível conectar ao servidor.'
    }

    const status = error.response.status

    if (status >= 500) {
      return 'O servidor está temporariamente indisponível. Tente novamente.'
    }

    const mensagem = error.response.data?.mensagem

    if (typeof mensagem === 'string' && mensagem) {
      return mensagem
    }

    switch (status) {
      case 400:
        return 'Verifique os dados informados.'

      case 401:
        return 'Credenciais inválidas ou sessão expirada.'

      case 403:
        return 'Você não possui permissão para esta operação.'

      case 404:
        return 'O recurso solicitado não foi encontrado.'

      case 409:
        return 'Já existe um registro com esses dados.'

      default:
        return 'Não foi possível concluir a operação.'
    }
  }

  return 'Ocorreu um erro inesperado.'
}
