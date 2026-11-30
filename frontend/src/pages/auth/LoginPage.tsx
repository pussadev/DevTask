
import { useState } from 'react'

import {
  ArrowRight,
  LockKeyhole,
  Mail,
  AlertCircle,
} from 'lucide-react'

import {
  Link,
  useNavigate,
} from 'react-router-dom'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { toast } from 'sonner'

import { Button } from '../../components/ui/Button'
import { Input } from '../../components/ui/Input'
import { useAuth } from '../../hooks/useAuth'
import { getApiError } from '../../lib/api-error'

import {
  loginSchema,
  type LoginFormData,
} from '../../schemas/auth.schema'

export function LoginPage() {
  const { login } = useAuth()

  const navigate = useNavigate()

  const [erro, setErro] = useState('')

  const {
    register,
    handleSubmit,
    formState: {
      errors,
      isSubmitting,
    },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),

    defaultValues: {
      email: '',
      senha: '',
    },
  })

  async function onSubmit(
    dados: LoginFormData,
  ) {
    setErro('')

    try {
      await login(dados)

      toast.success('Login realizado com sucesso!')

      navigate('/dashboard', {
        replace: true,
      })
    } catch (error) {
      setErro(getApiError(error))
    }
  }

  return (
    <>
      <h1 className="text-2xl font-bold tracking-tight">
        Bem-vindo de volta
      </h1>

      <p className="mt-2 text-sm text-muted">
        Entre na sua conta para continuar.
      </p>

      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="mt-7 space-y-5"
      >
        {erro && (
          <div
            role="alert"
            className="flex items-start gap-3 rounded-lg border border-danger/30 bg-danger/10 p-3 text-sm text-red-300"
          >
            <AlertCircle
              size={18}
              className="shrink-0"
              aria-hidden="true"
            />

            <span>{erro}</span>
          </div>
        )}

        <Input
          label="E-mail"
          type="email"
          placeholder="seu@email.com"
          autoComplete="email"
          icone={<Mail size={18} />}
          erro={errors.email?.message}
          disabled={isSubmitting}
          {...register('email')}
        />

        <Input
          label="Senha"
          type="password"
          placeholder="Digite sua senha"
          autoComplete="current-password"
          icone={<LockKeyhole size={18} />}
          erro={errors.senha?.message}
          disabled={isSubmitting}
          {...register('senha')}
        />

        <Button
          type="submit"
          carregando={isSubmitting}
          className="w-full"
        >
          {isSubmitting ? 'Entrando...' : 'Entrar'}

          {!isSubmitting && (
            <ArrowRight size={18} aria-hidden="true" />
          )}
        </Button>
      </form>

      <p className="mt-6 text-center text-sm text-muted">
        Não possui uma conta?{' '}

        <Link
          to="/cadastro"
          className="font-medium text-blue-400 hover:underline"
        >
          Cadastre-se
        </Link>
      </p>
    </>
  )
}
