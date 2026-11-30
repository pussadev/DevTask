
import { useState } from 'react'

import {
  User,
  Mail,
  LockKeyhole,
  UserPlus,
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
  cadastroSchema,
  type CadastroFormData,
} from '../../schemas/auth.schema'

export function CadastroPage() {
  const { cadastrar } = useAuth()

  const navigate = useNavigate()

  const [erro, setErro] = useState('')

  const {
    register,
    handleSubmit,
    formState: {
      errors,
      isSubmitting,
    },
  } = useForm<CadastroFormData>({
    resolver: zodResolver(cadastroSchema),

    defaultValues: {
      nome: '',
      email: '',
      senha: '',
      confirmarSenha: '',
    },
  })

  async function onSubmit(
    dados: CadastroFormData,
  ) {
    setErro('')

    try {
      await cadastrar({
        nome: dados.nome,
        email: dados.email,
        senha: dados.senha,
      })

      toast.success(
        'Conta criada com sucesso! Faça seu login.',
      )

      navigate('/login', {
        replace: true,
      })
    } catch (error) {
      setErro(getApiError(error))
    }
  }

  return (
    <>
      <h1 className="text-2xl font-bold tracking-tight">
        Crie sua conta
      </h1>

      <p className="mt-2 text-sm text-muted">
        Comece a organizar sua jornada de aprendizado.
      </p>

      <form
        noValidate
        onSubmit={handleSubmit(onSubmit)}
        className="mt-7 space-y-4"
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
          label="Nome completo"
          placeholder="Seu nome"
          autoComplete="name"
          icone={<User size={18} />}
          erro={errors.nome?.message}
          disabled={isSubmitting}
          {...register('nome')}
        />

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
          placeholder="Mínimo de 8 caracteres"
          autoComplete="new-password"
          icone={<LockKeyhole size={18} />}
          erro={errors.senha?.message}
          disabled={isSubmitting}
          {...register('senha')}
        />

        <Input
          label="Confirmar senha"
          type="password"
          placeholder="Repita sua senha"
          autoComplete="new-password"
          icone={<LockKeyhole size={18} />}
          erro={errors.confirmarSenha?.message}
          disabled={isSubmitting}
          {...register('confirmarSenha')}
        />

        <Button
          type="submit"
          carregando={isSubmitting}
          className="mt-2 w-full"
        >
          {isSubmitting
            ? 'Criando conta...'
            : 'Criar conta'}

          {!isSubmitting && (
            <UserPlus size={18} aria-hidden="true" />
          )}
        </Button>
      </form>

      <p className="mt-6 text-center text-sm text-muted">
        Já possui uma conta?{' '}

        <Link
          to="/login"
          className="font-medium text-blue-400 hover:underline"
        >
          Entrar
        </Link>
      </p>
    </>
  )
}
