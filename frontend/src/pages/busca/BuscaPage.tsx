
import { useState } from 'react'
import type { FormEvent } from 'react'

import {
  Search,
  Binary,
  Info,
  AlertCircle,
  Clock3,
  ListTodo,
  X,
} from 'lucide-react'

import {
  useBusca,
  type AlgoritmoBusca,
} from '../../hooks/useBusca'

import { Button } from '../../components/ui/Button'
import { Input } from '../../components/ui/Input'
import { StatCard } from '../../components/ui/StatCard'

import { AlgoritmoCard } from '../../components/busca/AlgoritmoCard'
import { ResultadoBuscaCard } from '../../components/busca/ResultadoBuscaCard'

import { getApiError } from '../../lib/api-error'

export function BuscaPage() {
  const {
    tarefas,
    metas,
    carregandoTarefas,
    erroTarefas,
    buscar,
    resultado,
    buscando,
    erro,
    limpar,
  } = useBusca()

  const [algoritmo, setAlgoritmo] =
    useState<AlgoritmoBusca>('LINEAR')

  const [termo, setTermo] = useState('')

  const [erroCampo, setErroCampo] = useState('')

  const linear = algoritmo === 'LINEAR'

  function selecionarAlgoritmo(
    novoAlgoritmo: AlgoritmoBusca,
  ) {
    if (buscando || novoAlgoritmo === algoritmo) {
      return
    }

    setAlgoritmo(novoAlgoritmo)
    setTermo('')
    setErroCampo('')
    limpar()
  }

  function limparBusca() {
    setTermo('')
    setErroCampo('')
    limpar()
  }

  function buscarNomeMeta(metaId: number) {
    return metas.find(
      (meta) => meta.id === metaId,
    )?.titulo ?? 'Meta vinculada'
  }

  async function executarBusca(
    event: FormEvent<HTMLFormElement>,
  ) {
    event.preventDefault()

    if (buscando) return

    const valor = termo.trim()

    setErroCampo('')
    limpar()

    if (!valor) {
      setErroCampo(
        linear
          ? 'Informe um título para pesquisar.'
          : 'Informe o ID da tarefa.',
      )

      return
    }

    if (linear && valor.length > 120) {
      setErroCampo(
        'O título deve ter até 120 caracteres.',
      )

      return
    }

    if (!linear) {
      const id = Number(valor)

      if (
        !/^\d+$/.test(valor) ||
        !Number.isInteger(id) ||
        id <= 0 ||
        id > 2147483647
      ) {
        setErroCampo(
          'Informe um identificador inteiro positivo válido.',
        )

        return
      }
    }

    try {
      await buscar({
        algoritmo,
        termo: valor,
      })
    } catch {
      // O erro será apresentado pela interface.
    }
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight">
          Busca e ordenação
        </h1>

        <p className="mt-2 text-sm text-muted">
          Explore os algoritmos de estruturas de dados
          implementados no DevTask.
        </p>
      </header>

      <section
        aria-label="Algoritmos de busca"
        className="grid gap-4 sm:grid-cols-2"
      >
        <AlgoritmoCard
          algoritmo="LINEAR"
          selecionado={linear}
          bloqueado={buscando}
          onSelecionar={selecionarAlgoritmo}
        />

        <AlgoritmoCard
          algoritmo="BINARIA"
          selecionado={!linear}
          bloqueado={buscando}
          onSelecionar={selecionarAlgoritmo}
        />
      </section>

      <section className="rounded-xl border border-border bg-surface p-6">
        <div className="flex items-center gap-3">
          {linear ? (
            <Search
              size={22}
              className="text-blue-400"
              aria-hidden="true"
            />
          ) : (
            <Binary
              size={22}
              className="text-violet-400"
              aria-hidden="true"
            />
          )}

          <h2 className="text-lg font-semibold">
            {linear
              ? 'Pesquisar por título'
              : 'Pesquisar por identificador'}
          </h2>
        </div>

        <form
          noValidate
          onSubmit={executarBusca}
          className="mt-5 space-y-4"
        >
          <Input
            label={
              linear
                ? 'Título da tarefa'
                : 'ID da tarefa'
            }
            type="text"
            inputMode={linear ? 'text' : 'numeric'}
            placeholder={
              linear
                ? 'Ex.: Java, SQL, API...'
                : 'Ex.: 10'
            }
            maxLength={linear ? 120 : 10}
            value={termo}
            erro={erroCampo || undefined}
            disabled={buscando}
            onChange={(event) => {
              setTermo(event.target.value)
              setErroCampo('')
            }}
          />

          <div className="flex flex-wrap gap-3">
            <Button
              type="submit"
              carregando={buscando}
            >
              {!buscando && (
                <Search size={17} aria-hidden="true" />
              )}

              {buscando ? 'Buscando...' : 'Buscar'}
            </Button>

            <Button
              type="button"
              variant="secondary"
              disabled={buscando}
              onClick={limparBusca}
            >
              <X size={17} aria-hidden="true" />
              Limpar
            </Button>
          </div>
        </form>

        {!linear && (
          <div className="mt-6 border-t border-border pt-5">
            <h3 className="text-sm font-medium">
              Identificadores disponíveis
            </h3>

            <p className="mt-2 text-xs text-muted">
              Selecione uma tarefa para preencher seu ID.
            </p>

            {carregandoTarefas ? (
              <p className="mt-3 text-sm text-muted">
                Carregando tarefas...
              </p>
            ) : erroTarefas ? (
              <p className="mt-3 text-sm text-danger">
                {getApiError(erroTarefas)}
              </p>
            ) : tarefas.length === 0 ? (
              <p className="mt-3 text-sm text-muted">
                Nenhuma tarefa cadastrada.
              </p>
            ) : (
              <div className="mt-3 max-h-52 space-y-2 overflow-y-auto">
                {tarefas.map((tarefa) => (
                  <button
                    key={tarefa.id}
                    type="button"
                    disabled={buscando}
                    onClick={() => {
                      setTermo(String(tarefa.id))
                      setErroCampo('')
                    }}
                    className="flex w-full items-center gap-3 rounded-lg border border-border bg-background p-3 text-left text-sm hover:border-primary/40 disabled:opacity-50"
                  >
                    <span className="shrink-0 font-mono text-blue-400">
                      #{tarefa.id}
                    </span>

                    <span className="min-w-0 break-words">
                      {tarefa.titulo}
                    </span>
                  </button>
                ))}
              </div>
            )}
          </div>
        )}
      </section>

      {erro && (
        <section
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-5"
        >
          <div className="flex items-center gap-3 text-red-400">
            <AlertCircle size={22} />

            <h2 className="font-semibold">
              Não foi possível realizar a busca
            </h2>
          </div>

          <p className="mt-3 text-sm text-muted">
            {getApiError(erro)}
          </p>
        </section>
      )}

      {buscando ? (
        <div
          role="status"
          className="rounded-xl border border-border bg-surface p-8 text-center"
        >
          <p className="animate-pulse text-sm text-muted">
            Executando algoritmo no backend...
          </p>
        </div>
      ) : resultado ? (
        <section
          aria-label="Resultados da busca"
          aria-live="polite"
          className="space-y-4"
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <StatCard
              titulo="Resultados encontrados"
              valor={resultado.tarefas.length}
              descricao={
                resultado.algoritmo === 'LINEAR'
                  ? 'Busca linear'
                  : 'Busca binária'
              }
              icone={ListTodo}
            />

            <StatCard
              titulo="Tempo da consulta"
              valor={`${resultado.duracaoMs.toFixed(2)} ms`}
              descricao="Tempo total observado no cliente"
              icone={Clock3}
            />
          </div>

          <div>
            <h2 className="text-lg font-semibold">
              Resultados da busca
            </h2>

            <p className="mt-1 break-words text-sm text-muted">
              Termo pesquisado: {resultado.termo}
            </p>
          </div>

          {resultado.tarefas.length === 0 ? (
            <div className="rounded-xl border border-border bg-surface p-10 text-center">
              <Search
                size={40}
                className="mx-auto mb-4 text-muted"
                aria-hidden="true"
              />

              <h3 className="font-semibold">
                Nenhuma tarefa encontrada
              </h3>

              <p className="mt-2 text-sm text-muted">
                Experimente pesquisar outro título ou identificador.
              </p>
            </div>
          ) : (
            resultado.tarefas.map((tarefa) => (
              <ResultadoBuscaCard
                key={tarefa.id}
                tarefa={tarefa}
                nomeMeta={buscarNomeMeta(tarefa.metaId)}
              />
            ))
          )}
        </section>
      ) : !erro ? (
        <section className="rounded-xl border border-border bg-surface p-10 text-center">
          <Search
            size={40}
            className="mx-auto mb-4 text-muted"
            aria-hidden="true"
          />

          <h2 className="font-semibold">
            Realize sua primeira busca
          </h2>

          <p className="mt-2 text-sm text-muted">
            Escolha um algoritmo e informe o termo desejado.
          </p>
        </section>
      ) : null}

      <section className="rounded-xl border border-border bg-surface p-5">
        <div className="flex items-start gap-3">
          <Info
            size={22}
            className="mt-0.5 shrink-0 text-blue-400"
            aria-hidden="true"
          />

          <div>
            <h2 className="font-semibold">
              Como funciona o algoritmo?
            </h2>

            {linear ? (
              <p className="mt-2 text-sm leading-relaxed text-muted">
                A busca linear percorre sequencialmente
                as tarefas do usuário, verificando se
                seus títulos contêm o termo pesquisado.
                Como retorna todas as correspondências,
                sua complexidade temporal é O(n).
              </p>
            ) : (
              <p className="mt-2 text-sm leading-relaxed text-muted">
                A busca binária compara o identificador
                procurado com o elemento central de uma
                coleção ordenada, descartando metade
                do espaço de busca a cada etapa.
                O algoritmo isolado possui complexidade
                temporal O(log n) no pior caso.
              </p>
            )}

            <p className="mt-3 text-xs leading-relaxed text-muted">
              Os algoritmos são executados no backend Java.
              O tempo exibido inclui a comunicação HTTP,
              o acesso ao banco de dados e o processamento
              da requisição. Na busca binária, também existe
              o custo da ordenação prévia.
            </p>
          </div>
        </div>
      </section>
    </div>
  )
}
