
import { createContext } from 'react'

import type {
  LoginRequest,
  CadastroRequest,
  Usuario,
} from '../types/api'

export interface AuthContextData {
  usuario: Usuario | null
  autenticado: boolean
  carregando: boolean

  login: (dados: LoginRequest) => Promise<void>
  cadastrar: (dados: CadastroRequest) => Promise<void>
  logout: () => void
}

export const AuthContext =
  createContext<AuthContextData | undefined>(undefined)
