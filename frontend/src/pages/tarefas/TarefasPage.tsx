
import { useState } from 'react'

import {
  Link,
  useSearchParams,
} from 'react-router-dom'

import {
  Plus,
  Search,
  RefreshCw,
  AlertCircle,
  ListTodo,
  Circle,
  CircleCheck,
  PlayCircle,
} from 'lucide-react'

import { useTarefas } from '../../hooks/useTarefas'

import { Button } from '../../components/ui/Button'
import { Modal } from '../../components/ui/Modal'
import { StatCard } from '../../components/ui/StatCard'
import { ConfirmDialog } from '../../components/ui/ConfirmDialog'

import { TarefaCard } from '../../components/tarefas/TarefaCard'
import { TarefaForm } from '../../components/tarefas/TarefaForm'

import { getApiError } from '../../lib/api-error'

import type {
  Tarefa,
  TarefaRequest,
} from '../../types/api'

import type {
  TarefaCadastroFormData,
} from '../../schemas/tarefa.schema'

export function TarefasPage() {
  const {
    tarefas,
    metas,
    carregando,
    atualizando,
    erro,
    atualizarLista,
    cadastrar,
    atualizar,
    excluir,
    salvando,
    excluindo,
  } = useTarefas()

  const [searchParams, setSearchParams] =
    useSearchParams()

  const filtroMeta =
    searchParams.get('metaId') ?? 'TODAS'

  const [pesquisa, setPesquisa] = useState('')

  const [filtroStatus, setFiltroStatus] =
    useState('TODOS')

  const [formAberto, setFormAberto] =
    useState(false)

  const [tarefaEditando, setTarefaEditando] =
    useState<Tarefa | undefined>()

  const [tarefaExcluindo, setTarefaExcluindo] =
    useState<Tarefa | null>(null)

  const bloqueado = salvando || excluindo

  const metaSelecionada = metas.find(
    (meta) => String(meta.id) === filtroMeta,
  )

  const tarefasDaMeta = tarefas.filter(
    (tarefa) =>
      filtroMeta === 'TODAS' ||
      String(tarefa.metaId) === filtroMeta,
  )

  const pendentes = tarefasDaMeta.filter(
    (tarefa) => tarefa.status === 'PENDENTE',
  ).length

  const emAndamento = tarefasDaMeta.filter(
    (tarefa) => tarefa.status === 'EM_ANDAMENTO',
  ).length

  const concluidas = tarefasDaMeta.filter(
    (tarefa) => tarefa.status === 'CONCLUIDA',
  ).length

  const tarefasFiltradas = tarefasDaMeta.filter(
    (tarefa) => {
      const termo = pesquisa.trim().toLowerCase()

      const correspondePesquisa =
        tarefa.titulo.toLowerCase().includes(termo)

      const correspondeStatus =
        filtroStatus === 'TODOS' ||
        tarefa.status === filtroStatus

      return correspondePesquisa && correspondeStatus
    },
  )

  function selecionarMeta(valor: string) {
    setSearchParams((anteriores) => {
      const parametros =
        new URLSearchParams(anteriores)

      if (valor === 'TODAS') {
        parametros.delete('metaId')
      } else {
        parametros.set('metaId', valor)
      }

      return parametros
    })
  }

  function limparFiltros() {
    setPesquisa('')
    setFiltroStatus('TODOS')
    selecionarMeta('TODAS')
  }

  function abrirCadastro() {
    setTarefaEditando(undefined)
    setFormAberto(true)
  }

  function abrirEdicao(tarefa: Tarefa) {
    setTarefaEditando(tarefa)
    setFormAberto(true)
  }

  function fecharFormulario() {
    setFormAberto(false)
    setTarefaEditando(undefined)
  }

  async function salvar(
    formulario: TarefaCadastroFormData,
  ) {
    const { metaId, ...dados } = formulario

    if (tarefaEditando) {
      await atualizar({
        id: tarefaEditando.id,
        dados,
      })
    } else {
      await cadastrar({
        metaId,
        dados,
      })
    }

    fecharFormulario()
  }

  async function concluirTarefa(tarefa: Tarefa) {
    const dados: TarefaRequest = {
      titulo: tarefa.titulo,
      prazo: tarefa.prazo,
      status: 'CONCLUIDA',
      minutos: tarefa.minutos,
    }

    try {
      await atualizar({
        id: tarefa.id,
        dados,
      })
    } catch {
      // O hook apresenta a mensagem de erro.
    }
  }

  async function confirmarExclusao() {
    if (!tarefaExcluindo) return

    try {
      await excluir(tarefaExcluindo.id)
      setTarefaExcluindo(null)
    } catch {
      // O hook apresenta a mensagem de erro.
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">
            Minhas tarefas
          </h1>

          <p className="mt-2 text-sm text-muted">
            Gerencie suas atividades de aprendizado.
          </p>

          {metaSelecionada && (
            <p className="mt-2 text-sm text-blue-400">
              Meta: {metaSelecionada.titulo}
            </p>
          )}
        </div>

        <Button
          disabled={
            carregando ||
            Boolean(erro) ||
            metas.length === 0 ||
            bloqueado
          }
          onClick={abrirCadastro}
        >
          <Plus size={19} aria-hidden="true" />
          Nova tarefa
        </Button>
      </header>

      {!carregando && !erro && (
        <section
          aria-label="Indicadores de tarefas"
          className="grid gap-4 sm:grid-cols-3"
        >
          <StatCard
            titulo="Pendentes"
            valor={pendentes}
            descricao="Aguardando início"
            icone={Circle}
          />

          <StatCard
            titulo="Em andamento"
            valor={emAndamento}
            descricao="Atividades iniciadas"
            icone={PlayCircle}
          />

          <StatCard
            titulo="Concluídas"
            valor={concluidas}
            descricao="Atividades finalizadas"
            icone={CircleCheck}
          />
        </section>
      )}

      <section
        aria-label="Filtros de tarefas"
        className="flex flex-wrap gap-3 rounded-xl border border-border bg-surface p-4"
      >
        <div className="relative min-w-0 flex-1 basis-48">
          <Search
            size={18}
            className="absolute left-3 top-3.5 text-muted"
            aria-hidden="true"
          />

          <input
            type="search"
            aria-label="Pesquisar tarefas"
            placeholder="Pesquisar tarefas..."
            value={pesquisa}
            onChange={(event) =>
              setPesquisa(event.target.value)
            }
            className="min-h-11 w-full rounded-lg border border-border bg-background py-2.5 pl-10 pr-3 text-sm"
          />
        </div>

        <select
          aria-label="Filtrar por meta"
          value={filtroMeta}
          onChange={(event) =>
            selecionarMeta(event.target.value)
          }
          className="min-h-11 max-w-full rounded-lg border border-border bg-background px-3 text-sm"
        >
          <option value="TODAS">
            Todas as metas
          </option>

          {filtroMeta !== 'TODAS' &&
            !metaSelecionada && (
              <option value={filtroMeta}>
                Meta selecionada
              </option>
            )}

          {metas.map((meta) => (
            <option
              key={meta.id}
              value={meta.id}
            >
              {meta.titulo}
            </option>
          ))}
        </select>

        <select
          aria-label="Filtrar por status"
          value={filtroStatus}
          onChange={(event) =>
            setFiltroStatus(event.target.value)
          }
          className="min-h-11 rounded-lg border border-border bg-background px-3 text-sm"
        >
          <option value="TODOS">
            Todos os status
          </option>

          <option value="PENDENTE">
            Pendente
          </option>

          <option value="EM_ANDAMENTO">
            Em andamento
          </option>

          <option value="CONCLUIDA">
            Concluída
          </option>
        </select>

        <Button
          variant="secondary"
          carregando={atualizando}
          onClick={() => void atualizarLista()}
          aria-label="Atualizar tarefas"
        >
          {!atualizando && (
            <RefreshCw
              size={17}
              aria-hidden="true"
            />
          )}

          Atualizar
        </Button>
      </section>

      {erro ? (
        <section
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-6"
        >
          <div className="flex items-center gap-3 text-red-400">
            <AlertCircle size={22} />

            <h2 className="font-semibold">
              Não foi possível carregar as tarefas
            </h2>
          </div>

          <p className="mt-3 text-sm text-muted">
            {getApiError(erro)}
          </p>

          <Button
            className="mt-4"
            carregando={atualizando}
            onClick={() => void atualizarLista()}
          >
            Tentar novamente
          </Button>
        </section>
      ) : carregando ? (
        <div
          role="status"
          aria-label="Carregando tarefas"
          className="space-y-4"
        >
          {Array.from(
            { length: 3 },
            (_, indice) => (
              <div
                key={indice}
                className="h-36 animate-pulse rounded-xl border border-border bg-surface"
              />
            ),
          )}
        </div>
      ) : metas.length === 0 ? (
        <section className="rounded-xl border border-border bg-surface p-12 text-center">
          <ListTodo
            size={48}
            className="mx-auto mb-5 text-primary"
            aria-hidden="true"
          />

          <h2 className="text-xl font-semibold">
            Crie uma meta primeiro
          </h2>

          <p className="mt-2 text-sm text-muted">
            Toda tarefa precisa estar vinculada
            a uma meta de aprendizado.
          </p>

          <Link
            to="/metas"
            className="mt-6 inline-flex rounded-lg bg-primary px-4 py-3 text-sm font-medium text-white hover:bg-primary-hover"
          >
            Ir para minhas metas
          </Link>
        </section>
      ) : tarefas.length === 0 ? (
        <section className="rounded-xl border border-border bg-surface p-12 text-center">
          <ListTodo
            size={48}
            className="mx-auto mb-5 text-primary"
            aria-hidden="true"
          />

          <h2 className="text-xl font-semibold">
            Nenhuma tarefa cadastrada
          </h2>

          <p className="mt-2 text-sm text-muted">
            Divida suas metas em pequenas atividades
            e acompanhe seu progresso.
          </p>

          <Button
            className="mt-6"
            onClick={abrirCadastro}
          >
            <Plus size={18} />
            Criar primeira tarefa
          </Button>
        </section>
      ) : tarefasFiltradas.length === 0 ? (
        <section className="rounded-xl border border-border bg-surface p-12 text-center">
          <Search
            size={38}
            className="mx-auto mb-4 text-muted"
            aria-hidden="true"
          />

          <h2 className="font-semibold">
            Nenhuma tarefa encontrada
          </h2>

          <p className="mt-2 text-sm text-muted">
            Altere os filtros ou cadastre uma nova tarefa.
          </p>

          <div className="mt-5 flex flex-wrap justify-center gap-3">
            <Button
              variant="secondary"
              onClick={limparFiltros}
            >
              Limpar filtros
            </Button>

            <Button
              disabled={bloqueado}
              onClick={abrirCadastro}
            >
              Nova tarefa
            </Button>
          </div>
        </section>
      ) : (
        <>
          <p className="text-sm text-muted">
            Exibindo {tarefasFiltradas.length} de{' '}
            {tarefasDaMeta.length} tarefas
          </p>

          <section
            aria-label="Tarefas cadastradas"
            className="space-y-4"
          >
            {tarefasFiltradas.map((tarefa) => (
              <TarefaCard
                key={tarefa.id}
                tarefa={tarefa}
                nomeMeta={
                  metas.find(
                    (meta) =>
                      meta.id === tarefa.metaId,
                  )?.titulo ?? 'Meta vinculada'
                }
                bloqueado={bloqueado}
                onEditar={abrirEdicao}
                onExcluir={setTarefaExcluindo}
                onConcluir={(item) =>
                  void concluirTarefa(item)
                }
              />
            ))}
          </section>
        </>
      )}

      <Modal
        aberto={formAberto}
        titulo={
          tarefaEditando
            ? 'Editar tarefa'
            : 'Nova tarefa'
        }
        descricao={
          tarefaEditando
            ? 'Atualize sua atividade de aprendizado.'
            : 'Adicione uma atividade à sua meta.'
        }
        onClose={fecharFormulario}
        bloqueado={salvando}
      >
        {formAberto && (
          <TarefaForm
            key={tarefaEditando?.id ?? 'nova'}
            tarefa={tarefaEditando}
            metas={metas}
            metaIdInicial={metaSelecionada?.id}
            salvando={salvando}
            onSalvar={salvar}
            onCancelar={fecharFormulario}
          />
        )}
      </Modal>

      <ConfirmDialog
        aberto={Boolean(tarefaExcluindo)}
        titulo="Excluir tarefa"
        mensagem={`Tem certeza de que deseja excluir a tarefa "${tarefaExcluindo?.titulo ?? ''}"? O progresso da meta será recalculado. Esta ação não poderá ser desfeita.`}
        carregando={excluindo}
        onCancelar={() => setTarefaExcluindo(null)}
        onConfirmar={() => void confirmarExclusao()}
      />
    </div>
  )
}
