
import {
  useCallback,
  useEffect,
  useState,
} from 'react'

import type { ReactNode } from 'react'

import { AuthContext } from './auth-context'
import { authService } from '../services/auth.service'
import { session } from '../lib/session'
import { queryClient } from '../lib/query-client'

import type {
  Usuario,
  LoginRequest,
  CadastroRequest,
} from '../types/api'

interface AuthProviderProps {
  children: ReactNode
}

export function AuthProvider({
  children,
}: AuthProviderProps) {
  const [usuario, setUsuario] =
    useState<Usuario | null>(null)

  const [carregando, setCarregando] =
    useState(true)

  const logout = useCallback(() => {
    session.clear()

    queryClient.clear()

    setUsuario(null)
  }, [])

  useEffect(() => {
    let ativo = true

    async function restaurarSessao() {
      try {
        if (!session.getToken()) {
          return
        }

        const dados = await authService.me()

        if (ativo) {
          setUsuario(dados)
        }
      } catch {
        if (ativo) {
          logout()
        }
      } finally {
        if (ativo) {
          setCarregando(false)
        }
      }
    }

    function tratarSessaoExpirada() {
      logout()
    }

    window.addEventListener(
      'devtask:unauthorized',
      tratarSessaoExpirada,
    )

    void restaurarSessao()

    return () => {
      ativo = false

      window.removeEventListener(
        'devtask:unauthorized',
        tratarSessaoExpirada,
      )
    }
  }, [logout])

  useEffect(() => {
    if (!usuario) {
      return
    }

    const intervalo = window.setInterval(() => {
      if (!session.isAuthenticated()) {
        logout()
      }
    }, 1000)

    return () => {
      window.clearInterval(intervalo)
    }
  }, [usuario, logout])

  async function login(
    dados: LoginRequest,
  ): Promise<void> {
    const resposta = await authService.login(dados)

    queryClient.clear()

    session.save(
      resposta.token,
      resposta.expiresIn,
    )

    setUsuario(resposta.usuario)
  }

  async function cadastrar(
    dados: CadastroRequest,
  ): Promise<void> {
    await authService.cadastrar(dados)
  }

  return (
    <AuthContext.Provider
      value={{
        usuario,
        autenticado: usuario !== null,
        carregando,
        login,
        cadastrar,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}
