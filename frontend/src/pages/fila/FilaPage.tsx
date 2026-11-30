
import { useState } from 'react'
import { Link } from 'react-router-dom'

import {
  ListOrdered,
  Layers,
  PlayCircle,
  RefreshCw,
  CheckCircle2,
  AlertCircle,
  Info,
  CalendarDays,
  Clock3,
  LoaderCircle,
  ArrowRight,
} from 'lucide-react'

import { useFila } from '../../hooks/useFila'

import { Button } from '../../components/ui/Button'
import { Modal } from '../../components/ui/Modal'
import { StatCard } from '../../components/ui/StatCard'

import { FilaItem } from '../../components/fila/FilaItem'

import { getApiError } from '../../lib/api-error'

import {
  formatarData,
  formatarTempo,
} from '../../lib/formatters'

export function FilaPage() {
  const {
    fila,
    metas,
    proxima,
    carregando,
    carregandoProxima,
    atualizando,
    erro,
    erroProxima,
    atualizarLista,
    concluirProxima,
    concluindo,
  } = useFila()

  const [confirmacaoAberta, setConfirmacaoAberta] =
    useState(false)

  const [idConfirmado, setIdConfirmado] =
    useState<number | null>(null)

  const proximaConsistente =
    proxima !== null &&
    fila[0]?.id === proxima.id

  function buscarNomeMeta(metaId: number) {
    return metas.find(
      (meta) => meta.id === metaId,
    )?.titulo ?? 'Meta vinculada'
  }

  function abrirConfirmacao() {
    if (!proxima || !proximaConsistente) return

    setIdConfirmado(proxima.id)
    setConfirmacaoAberta(true)
  }

  function fecharConfirmacao() {
    setConfirmacaoAberta(false)
    setIdConfirmado(null)
  }

  async function confirmarConclusao() {
    if (
      !proxima ||
      !proximaConsistente ||
      proxima.id !== idConfirmado ||
      concluindo
    ) {
      return
    }

    try {
      await concluirProxima()
      fecharConfirmacao()
    } catch {
      // O hook apresenta a mensagem de erro.
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">
            Fila de estudos
          </h1>

          <p className="mt-2 text-sm text-muted">
            Organize suas atividades por ordem de entrada.
          </p>
        </div>

        <Button
          variant="secondary"
          carregando={atualizando}
          disabled={concluindo}
          onClick={() => void atualizarLista()}
        >
          {!atualizando && (
            <RefreshCw
              size={17}
              aria-hidden="true"
            />
          )}

          Atualizar fila
        </Button>
      </header>

      {erro ? (
        <section
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-6"
        >
          <div className="flex items-center gap-3 text-red-400">
            <AlertCircle size={22} />

            <h2 className="font-semibold">
              Não foi possível carregar a fila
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
          aria-label="Carregando fila de estudos"
          className="space-y-4"
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="h-32 animate-pulse rounded-xl border border-border bg-surface" />

            <div className="h-32 animate-pulse rounded-xl border border-border bg-surface" />
          </div>

          <div className="h-56 animate-pulse rounded-xl border border-border bg-surface" />
        </div>
      ) : (
        <>
          <section
            aria-label="Indicadores da fila"
            className="grid gap-4 sm:grid-cols-2"
          >
            <StatCard
              titulo="Tarefas na fila"
              valor={fila.length}
              descricao="Atividades ainda não concluídas"
              icone={ListOrdered}
            />

            <StatCard
              titulo="Estratégia de organização"
              valor="FIFO"
              descricao="First In, First Out"
              icone={Layers}
            />
          </section>

          {fila.length === 0 ? (
            <section className="rounded-xl border border-border bg-surface p-12 text-center">
              <CheckCircle2
                size={52}
                className="mx-auto mb-5 text-success"
                aria-hidden="true"
              />

              <h2 className="text-xl font-semibold">
                Sua fila está vazia!
              </h2>

              <p className="mx-auto mt-3 max-w-md text-sm text-muted">
                Não existem tarefas aguardando execução.
                Cadastre novas atividades ou acompanhe
                suas tarefas concluídas.
              </p>

              <Link
                to="/tarefas"
                className="mt-6 inline-flex items-center gap-2 rounded-lg bg-primary px-4 py-3 text-sm font-medium text-white hover:bg-primary-hover"
              >
                Ir para tarefas

                <ArrowRight
                  size={16}
                  aria-hidden="true"
                />
              </Link>
            </section>
          ) : (
            <>
              <section className="rounded-xl border border-primary/40 bg-surface p-6">
                <div className="flex items-center gap-2 text-blue-400">
                  <PlayCircle
                    size={21}
                    aria-hidden="true"
                  />

                  <h2 className="font-semibold">
                    Próxima tarefa
                  </h2>
                </div>

                {erroProxima ? (
                  <div
                    role="alert"
                    className="mt-4 space-y-3"
                  >
                    <p className="text-sm text-danger">
                      {getApiError(erroProxima)}
                    </p>

                    <Button
                      variant="secondary"
                      carregando={atualizando}
                      onClick={() => void atualizarLista()}
                    >
                      Atualizar fila
                    </Button>
                  </div>
                ) : carregandoProxima ? (
                  <div
                    role="status"
                    className="flex items-center gap-3 py-8 text-sm text-muted"
                  >
                    <LoaderCircle
                      size={22}
                      className="animate-spin"
                    />

                    Consultando próxima tarefa...
                  </div>
                ) : proxima && proximaConsistente ? (
                  <>
                    <h3 className="mt-5 break-words text-2xl font-bold">
                      {proxima.titulo}
                    </h3>

                    <p className="mt-2 text-sm text-muted">
                      {buscarNomeMeta(proxima.metaId)}
                    </p>

                    <div className="mt-5 flex flex-wrap gap-5 text-sm text-muted">
                      <span className="flex items-center gap-2">
                        <CalendarDays
                          size={17}
                          aria-hidden="true"
                        />

                        Prazo: {formatarData(proxima.prazo)}
                      </span>

                      <span className="flex items-center gap-2">
                        <Clock3
                          size={17}
                          aria-hidden="true"
                        />

                        {formatarTempo(proxima.minutos)}
                      </span>
                    </div>

                    <Button
                      className="mt-6"
                      disabled={concluindo || atualizando}
                      onClick={abrirConfirmacao}
                    >
                      <CheckCircle2
                        size={18}
                        aria-hidden="true"
                      />

                      Concluir próxima tarefa
                    </Button>
                  </>
                ) : (
                  <div
                    role="status"
                    className="mt-4 space-y-3"
                  >
                    <p className="text-sm text-muted">
                      A fila foi alterada.
                      Atualize para consultar a próxima tarefa.
                    </p>

                    <Button
                      variant="secondary"
                      carregando={atualizando}
                      onClick={() => void atualizarLista()}
                    >
                      Atualizar fila
                    </Button>
                  </div>
                )}
              </section>

              <section
                aria-label="Ordem de execução"
                className="space-y-4"
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h2 className="text-lg font-semibold">
                    Ordem de execução
                  </h2>

                  <span className="text-sm text-muted">
                    {fila.length} tarefa(s) na fila
                  </span>
                </div>

                {fila.map((tarefa, indice) => (
                  <FilaItem
                    key={tarefa.id}
                    tarefa={tarefa}
                    posicao={indice + 1}
                    nomeMeta={buscarNomeMeta(tarefa.metaId)}
                  />
                ))}
              </section>
            </>
          )}

          <section className="rounded-xl border border-border bg-surface p-5">
            <div className="flex items-start gap-3">
              <Info
                size={22}
                className="mt-0.5 shrink-0 text-blue-400"
                aria-hidden="true"
              />

              <div>
                <h2 className="font-semibold">
                  Como funciona a fila?
                </h2>

                <p className="mt-2 text-sm leading-relaxed text-muted">
                  O DevTask utiliza uma estrutura FIFO
                  implementada no backend Java.
                  As tarefas não concluídas são organizadas
                  pela ordem de criação. Ao concluir a
                  primeira atividade, a próxima assume
                  o início da fila.
                </p>

                <p className="mt-3 text-xs text-muted">
                  A conclusão também atualiza automaticamente
                  o progresso da meta vinculada.
                </p>
              </div>
            </div>
          </section>
        </>
      )}

      <Modal
        aberto={confirmacaoAberta}
        titulo="Concluir próxima tarefa"
        descricao="Confirme a conclusão da primeira atividade da fila."
        onClose={fecharConfirmacao}
        bloqueado={concluindo}
      >
        <div className="space-y-5">
          <div className="flex items-start gap-3">
            <CheckCircle2
              size={28}
              className="shrink-0 text-success"
              aria-hidden="true"
            />

            <div>
              <p className="font-medium">
                {proxima?.titulo ?? 'Próxima tarefa'}
              </p>

              <p className="mt-2 text-sm text-muted">
                A atividade será marcada como concluída
                e removida da fila de estudos.
                Seu registro continuará disponível
                na página de tarefas.
              </p>
            </div>
          </div>

          {(!proximaConsistente ||
            proxima?.id !== idConfirmado) &&
            !concluindo && (
              <p
                role="alert"
                className="text-sm text-danger"
              >
                A próxima tarefa foi alterada.
                Cancele e consulte novamente a fila.
              </p>
            )}

          <div className="flex flex-wrap justify-end gap-3 border-t border-border pt-5">
            <Button
              variant="secondary"
              disabled={concluindo}
              onClick={fecharConfirmacao}
            >
              Cancelar
            </Button>

            <Button
              carregando={concluindo}
              disabled={
                atualizando ||
                !proximaConsistente ||
                proxima?.id !== idConfirmado
              }
              onClick={() => void confirmarConclusao()}
            >
              {concluindo
                ? 'Concluindo...'
                : 'Confirmar conclusão'}
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  )
}
