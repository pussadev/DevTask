
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { toast } from 'sonner'

import {
  UserRound,
  Mail,
  Hash,
  ShieldCheck,
  Target,
  CheckCircle2,
  Clock3,
  TrendingUp,
  LogOut,
  RefreshCw,
  AlertCircle,
} from 'lucide-react'

import { useAuth } from '../../hooks/useAuth'
import { useDashboard } from '../../hooks/useDashboard'

import { Button } from '../../components/ui/Button'
import { Modal } from '../../components/ui/Modal'
import { StatCard } from '../../components/ui/StatCard'

import { formatarTempo } from '../../lib/formatters'
import { getApiError } from '../../lib/api-error'

export function PerfilPage() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()

  const {
    indicadores,
    carregando,
    atualizando,
    erro,
    atualizar,
  } = useDashboard()

  const [confirmacaoAberta, setConfirmacaoAberta] =
    useState(false)

  if (!usuario) return null

  const iniciais = usuario.nome
    .trim()
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((nome) => nome.charAt(0).toUpperCase())
    .join('')

  function encerrarSessao() {
    logout()

    toast.success('Sessão encerrada com sucesso.')

    navigate('/login', {
      replace: true,
    })
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight">
          Meu perfil
        </h1>

        <p className="mt-2 text-sm text-muted">
          Consulte sua conta e acompanhe
          sua evolução nos estudos.
        </p>
      </header>

      <section
        aria-label="Informações pessoais"
        className="rounded-xl border border-border bg-surface p-6"
      >
        <div className="flex flex-wrap items-center gap-5">
          <div
            aria-hidden="true"
            className="flex size-20 shrink-0 items-center justify-center rounded-full bg-primary text-3xl font-bold text-white"
          >
            {iniciais || <UserRound size={32} />}
          </div>

          <div className="min-w-0 flex-1">
            <h2 className="break-words text-2xl font-bold">
              {usuario.nome}
            </h2>

            <p className="mt-2 break-all text-sm text-muted">
              {usuario.email}
            </p>

            <span className="mt-3 inline-flex items-center gap-2 rounded-full bg-green-500/10 px-3 py-1.5 text-xs font-medium text-green-400">
              <ShieldCheck
                size={15}
                aria-hidden="true"
              />

              Sessão autenticada
            </span>
          </div>
        </div>

        <div className="mt-6 grid gap-4 border-t border-border pt-6 sm:grid-cols-2">
          <div className="flex items-start gap-3 rounded-lg bg-background p-4">
            <UserRound
              size={20}
              className="shrink-0 text-blue-400"
              aria-hidden="true"
            />

            <div className="min-w-0">
              <p className="text-xs text-muted">
                Nome completo
              </p>

              <p className="mt-1 break-words text-sm font-medium">
                {usuario.nome}
              </p>
            </div>
          </div>

          <div className="flex items-start gap-3 rounded-lg bg-background p-4">
            <Mail
              size={20}
              className="shrink-0 text-blue-400"
              aria-hidden="true"
            />

            <div className="min-w-0">
              <p className="text-xs text-muted">
                E-mail
              </p>

              <p className="mt-1 break-all text-sm font-medium">
                {usuario.email}
              </p>
            </div>
          </div>

          <div className="flex items-start gap-3 rounded-lg bg-background p-4">
            <Hash
              size={20}
              className="shrink-0 text-blue-400"
              aria-hidden="true"
            />

            <div>
              <p className="text-xs text-muted">
                Identificador da conta
              </p>

              <p className="mt-1 font-mono text-sm font-medium">
                #{usuario.id}
              </p>
            </div>
          </div>

          <div className="flex items-start gap-3 rounded-lg bg-background p-4">
            <ShieldCheck
              size={20}
              className="shrink-0 text-success"
              aria-hidden="true"
            />

            <div>
              <p className="text-xs text-muted">
                Autenticação
              </p>

              <p className="mt-1 text-sm font-medium">
                JWT — Bearer Token
              </p>
            </div>
          </div>
        </div>
      </section>

      <section
        aria-label="Estatísticas individuais"
        className="space-y-4"
      >
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="text-lg font-semibold">
              Minha evolução
            </h2>

            <p className="mt-1 text-sm text-muted">
              Indicadores das suas atividades de estudo.
            </p>
          </div>

          <Button
            variant="secondary"
            carregando={atualizando}
            onClick={() => void atualizar()}
          >
            {!atualizando && (
              <RefreshCw
                size={16}
                aria-hidden="true"
              />
            )}

            Atualizar
          </Button>
        </div>

        {erro ? (
          <div
            role="alert"
            className="rounded-xl border border-danger/30 bg-danger/10 p-5"
          >
            <div className="flex items-center gap-3 text-red-400">
              <AlertCircle size={22} />

              <p className="font-semibold">
                Não foi possível carregar os indicadores
              </p>
            </div>

            <p className="mt-3 text-sm text-muted">
              {getApiError(erro)}
            </p>
          </div>
        ) : carregando ? (
          <div
            role="status"
            aria-label="Carregando indicadores"
            className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4"
          >
            {Array.from({ length: 4 }, (_, indice) => (
              <div
                key={indice}
                className="h-32 animate-pulse rounded-xl border border-border bg-surface"
              />
            ))}
          </div>
        ) : (
          <>
            <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
              <StatCard
                titulo="Metas cadastradas"
                valor={indicadores.totalMetas}
                descricao="Objetivos de estudo"
                icone={Target}
              />

              <StatCard
                titulo="Tarefas concluídas"
                valor={indicadores.concluidas}
                descricao={`De ${indicadores.totalTarefas} tarefas`}
                icone={CheckCircle2}
              />

              <StatCard
                titulo="Tempo de estudo"
                valor={formatarTempo(indicadores.minutos)}
                descricao="Tempo registrado"
                icone={Clock3}
              />

              <StatCard
                titulo="Progresso geral"
                valor={`${indicadores.progressoGeral}%`}
                descricao="Percentual de conclusão"
                icone={TrendingUp}
              />
            </div>

            <div className="rounded-xl border border-border bg-surface p-5">
              <div className="flex items-center justify-between gap-3">
                <h3 className="font-semibold">
                  Progresso dos estudos
                </h3>

                <span className="font-bold text-blue-400">
                  {indicadores.progressoGeral}%
                </span>
              </div>

              <div
                role="progressbar"
                aria-label="Progresso geral dos estudos"
                aria-valuemin={0}
                aria-valuemax={100}
                aria-valuenow={indicadores.progressoGeral}
                className="mt-4 h-3 overflow-hidden rounded-full bg-background"
              >
                <div
                  className="h-full rounded-full bg-primary transition-all duration-500"
                  style={{
                    width: `${indicadores.progressoGeral}%`,
                  }}
                />
              </div>

              <p className="mt-3 text-sm text-muted">
                {indicadores.concluidas} de{' '}
                {indicadores.totalTarefas} tarefas concluídas.
              </p>
            </div>
          </>
        )}
      </section>

      <section className="rounded-xl border border-border bg-surface p-6">
        <div className="flex items-center gap-3">
          <ShieldCheck
            size={24}
            className="text-success"
            aria-hidden="true"
          />

          <h2 className="text-lg font-semibold">
            Segurança da conta
          </h2>
        </div>

        <p className="mt-3 text-sm leading-relaxed text-muted">
          O DevTask utiliza autenticação baseada em JWT
          e verifica as permissões de acesso no backend.
          Os dados de estudo são vinculados à sua conta.
        </p>

        <div className="mt-5 border-t border-border pt-5">
          <h3 className="font-medium">
            Encerrar sessão
          </h3>

          <p className="mt-2 text-sm text-muted">
            Saia da sua conta neste navegador.
            Seus dados de estudo permanecerão salvos.
          </p>

          <Button
            variant="danger"
            className="mt-4"
            onClick={() => setConfirmacaoAberta(true)}
          >
            <LogOut
              size={17}
              aria-hidden="true"
            />

            Encerrar sessão
          </Button>
        </div>
      </section>

      <Modal
        aberto={confirmacaoAberta}
        titulo="Encerrar sessão"
        descricao="Você deseja sair da sua conta?"
        onClose={() => setConfirmacaoAberta(false)}
      >
        <div className="space-y-5">
          <p className="text-sm text-muted">
            Será necessário realizar o login novamente
            para acessar suas metas e tarefas.
          </p>

          <div className="flex flex-wrap justify-end gap-3 border-t border-border pt-5">
            <Button
              variant="secondary"
              onClick={() => setConfirmacaoAberta(false)}
            >
              Cancelar
            </Button>

            <Button
              variant="danger"
              onClick={encerrarSessao}
            >
              Sair da conta
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  )
}
