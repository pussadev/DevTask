
import { useState } from 'react'

import {
  ArrowDownUp,
  Clock3,
  ListOrdered,
  AlertCircle,
  Info,
  X,
} from 'lucide-react'

import {
  useOrdenacao,
  type AlgoritmoOrdenacao,
} from '../../hooks/useOrdenacao'

import { Button } from '../../components/ui/Button'
import { StatCard } from '../../components/ui/StatCard'

import { OrdenacaoCard } from '../../components/ordenacao/OrdenacaoCard'
import { OrdenacaoItem } from '../../components/ordenacao/OrdenacaoItem'

import { getApiError } from '../../lib/api-error'

export function OrdenacaoPage() {
  const {
    ordenar,
    resultado,
    ordenando,
    erro,
    limpar,
  } = useOrdenacao()

  const [algoritmo, setAlgoritmo] =
    useState<AlgoritmoOrdenacao>('BUBBLE')

  const bubble = algoritmo === 'BUBBLE'

  const quantidade = resultado
    ? resultado.algoritmo === 'BUBBLE'
      ? resultado.tarefas.length
      : resultado.metas.length
    : 0

  function selecionarAlgoritmo(
    novoAlgoritmo: AlgoritmoOrdenacao,
  ) {
    if (
      ordenando ||
      novoAlgoritmo === algoritmo
    ) {
      return
    }

    setAlgoritmo(novoAlgoritmo)
    limpar()
  }

  async function executarOrdenacao() {
    if (ordenando) return

    try {
      await ordenar(algoritmo)
    } catch {
      // O erro será apresentado na interface.
    }
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-bold tracking-tight">
          Busca e ordenação
        </h1>

        <p className="mt-2 text-sm text-muted">
          Organize seus registros utilizando
          algoritmos implementados no backend Java.
        </p>
      </header>

      <section
        aria-label="Algoritmos de ordenação"
        className="grid gap-4 sm:grid-cols-2"
      >
        <OrdenacaoCard
          algoritmo="BUBBLE"
          selecionado={bubble}
          bloqueado={ordenando}
          onSelecionar={selecionarAlgoritmo}
        />

        <OrdenacaoCard
          algoritmo="MERGE"
          selecionado={!bubble}
          bloqueado={ordenando}
          onSelecionar={selecionarAlgoritmo}
        />
      </section>

      <section className="rounded-xl border border-border bg-surface p-6">
        <h2 className="text-lg font-semibold">
          Critérios de ordenação
        </h2>

        <p className="mt-2 text-sm text-muted">
          {bubble
            ? 'As tarefas serão ordenadas pelos seguintes critérios:'
            : 'As metas serão ordenadas pelos seguintes critérios:'}
        </p>

        <ol className="mt-4 list-decimal space-y-2 pl-5 text-sm">
          {!bubble && (
            <li>
              Prioridade decrescente:
              alta, média e baixa.
            </li>
          )}

          <li>
            Prazo crescente:
            do mais próximo ao mais distante.
          </li>

          <li>
            Identificador crescente
            para desempate.
          </li>
        </ol>

        <div className="mt-6 flex flex-wrap gap-3">
          <Button
            carregando={ordenando}
            onClick={() => void executarOrdenacao()}
          >
            {!ordenando && (
              <ArrowDownUp
                size={17}
                aria-hidden="true"
              />
            )}

            {ordenando
              ? 'Ordenando...'
              : 'Executar ordenação'}
          </Button>

          <Button
            variant="secondary"
            disabled={ordenando}
            onClick={limpar}
          >
            <X
              size={17}
              aria-hidden="true"
            />

            Limpar
          </Button>
        </div>
      </section>

      {erro && (
        <section
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-5"
        >
          <div className="flex items-center gap-3 text-red-400">
            <AlertCircle size={22} />

            <h2 className="font-semibold">
              Não foi possível ordenar os registros
            </h2>
          </div>

          <p className="mt-3 text-sm text-muted">
            {getApiError(erro)}
          </p>
        </section>
      )}

      {ordenando ? (
        <section
          role="status"
          className="rounded-xl border border-border bg-surface p-10 text-center"
        >
          <p className="animate-pulse text-sm text-muted">
            Executando algoritmo no backend...
          </p>
        </section>
      ) : resultado ? (
        <section
          aria-label="Resultados da ordenação"
          aria-live="polite"
          className="space-y-4"
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <StatCard
              titulo="Registros ordenados"
              valor={quantidade}
              descricao={
                resultado.algoritmo === 'BUBBLE'
                  ? 'Tarefas — Bubble Sort'
                  : 'Metas — Merge Sort'
              }
              icone={ListOrdered}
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
              Resultado da ordenação
            </h2>

            <p className="mt-1 text-sm text-muted">
              Ordem retornada pelo backend Java.
            </p>
          </div>

          {quantidade === 0 ? (
            <div className="rounded-xl border border-border bg-surface p-10 text-center">
              <ListOrdered
                size={40}
                className="mx-auto mb-4 text-muted"
                aria-hidden="true"
              />

              <h3 className="font-semibold">
                Nenhum registro encontrado
              </h3>

              <p className="mt-2 text-sm text-muted">
                Cadastre atividades para utilizar
                os algoritmos de ordenação.
              </p>
            </div>
          ) : resultado.algoritmo === 'BUBBLE' ? (
            resultado.tarefas.map((tarefa, indice) => (
              <OrdenacaoItem
                key={tarefa.id}
                tipo="TAREFA"
                tarefa={tarefa}
                posicao={indice + 1}
              />
            ))
          ) : (
            resultado.metas.map((meta, indice) => (
              <OrdenacaoItem
                key={meta.id}
                tipo="META"
                meta={meta}
                posicao={indice + 1}
              />
            ))
          )}
        </section>
      ) : !erro ? (
        <section className="rounded-xl border border-border bg-surface p-10 text-center">
          <ArrowDownUp
            size={40}
            className="mx-auto mb-4 text-muted"
            aria-hidden="true"
          />

          <h2 className="font-semibold">
            Execute um algoritmo de ordenação
          </h2>

          <p className="mt-2 text-sm text-muted">
            Escolha Bubble Sort ou Merge Sort
            para visualizar os registros ordenados.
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

            {bubble ? (
              <p className="mt-2 text-sm leading-relaxed text-muted">
                O Bubble Sort compara elementos
                adjacentes e realiza trocas quando
                estão fora da ordem desejada.
                O processo é repetido até que a
                coleção esteja ordenada.
                Sua complexidade no pior caso
                é O(n²).
              </p>
            ) : (
              <p className="mt-2 text-sm leading-relaxed text-muted">
                O Merge Sort divide a coleção
                recursivamente em partes menores,
                ordena essas partes e realiza
                sua intercalação.
                Sua complexidade temporal
                é O(n log n).
              </p>
            )}

            <p className="mt-3 text-xs leading-relaxed text-muted">
              A ordenação é executada no backend Java
              e não modifica os registros persistidos.
              O tempo apresentado inclui a comunicação
              HTTP, o acesso ao banco de dados e
              o processamento da requisição.
            </p>
          </div>
        </div>
      </section>
    </div>
  )
}
