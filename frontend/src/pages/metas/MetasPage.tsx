
import { useState } from 'react'

import {
  Plus,
  Target,
  Search,
  RefreshCw,
  AlertCircle,
  LoaderCircle,
} from 'lucide-react'

import { useMetas } from '../../hooks/useMetas'

import { Button } from '../../components/ui/Button'
import { Modal } from '../../components/ui/Modal'
import { ConfirmDialog } from '../../components/ui/ConfirmDialog'
import { MetaCard } from '../../components/metas/MetaCard'
import { MetaForm } from '../../components/metas/MetaForm'

import { getApiError } from '../../lib/api-error'

import type { Meta } from '../../types/api'
import type { MetaFormData } from '../../schemas/meta.schema'

export function MetasPage() {
  const {
    metas,
    categorias,
    tecnologias,
    carregando,
    atualizando,
    erro,
    carregandoCatalogos,
    erroCatalogos,
    atualizarLista,
    atualizarCatalogos,
    cadastrar,
    atualizar,
    excluir,
    salvando,
    excluindo,
  } = useMetas()

  const [pesquisa, setPesquisa] = useState('')
  const [prioridade, setPrioridade] = useState('TODAS')

  const [formAberto, setFormAberto] = useState(false)

  const [metaEditando, setMetaEditando] =
    useState<Meta | undefined>()

  const [metaExcluindo, setMetaExcluindo] =
    useState<Meta | null>(null)

  const metasFiltradas = metas.filter((meta) => {
    const termo = pesquisa.trim().toLowerCase()

    const correspondePesquisa =
      meta.titulo.toLowerCase().includes(termo) ||
      meta.categoria.nome.toLowerCase().includes(termo) ||
      meta.tecnologias.some((tecnologia) =>
        tecnologia.nome.toLowerCase().includes(termo),
      )

    const correspondePrioridade =
      prioridade === 'TODAS' ||
      meta.prioridade === Number(prioridade)

    return correspondePesquisa && correspondePrioridade
  })

  function abrirCadastro() {
    setMetaEditando(undefined)
    setFormAberto(true)
  }

  function abrirEdicao(meta: Meta) {
    setMetaEditando(meta)
    setFormAberto(true)
  }

  function fecharFormulario() {
    setFormAberto(false)
    setMetaEditando(undefined)
  }

  async function salvar(dados: MetaFormData) {
    if (metaEditando) {
      await atualizar({
        id: metaEditando.id,
        dados,
      })
    } else {
      await cadastrar(dados)
    }

    fecharFormulario()
  }

  async function confirmarExclusao() {
    if (!metaExcluindo) return

    try {
      await excluir(metaExcluindo.id)
      setMetaExcluindo(null)
    } catch {
      // O hook exibe a mensagem de erro.
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">
            Minhas metas
          </h1>

          <p className="mt-2 text-sm text-muted">
            Organize seus objetivos de aprendizado.
          </p>
        </div>

        <Button onClick={abrirCadastro}>
          <Plus size={19} aria-hidden="true" />
          Nova meta
        </Button>
      </header>

      <section
        aria-label="Filtros de metas"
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
            aria-label="Pesquisar metas"
            placeholder="Pesquisar metas..."
            value={pesquisa}
            onChange={(event) =>
              setPesquisa(event.target.value)
            }
            className="min-h-11 w-full rounded-lg border border-border bg-background py-2.5 pl-10 pr-3 text-sm"
          />
        </div>

        <select
          aria-label="Filtrar por prioridade"
          value={prioridade}
          onChange={(event) =>
            setPrioridade(event.target.value)
          }
          className="min-h-11 rounded-lg border border-border bg-background px-3 text-sm"
        >
          <option value="TODAS">
            Todas as prioridades
          </option>

          <option value="3">Alta</option>
          <option value="2">Média</option>
          <option value="1">Baixa</option>
        </select>

        <Button
          variant="secondary"
          carregando={atualizando}
          onClick={() => void atualizarLista()}
          aria-label="Atualizar metas"
        >
          {!atualizando && (
            <RefreshCw size={17} aria-hidden="true" />
          )}

          Atualizar
        </Button>
      </section>

      {erro ? (
        <div
          role="alert"
          className="rounded-xl border border-danger/30 bg-danger/10 p-6"
        >
          <div className="flex items-center gap-3 text-red-400">
            <AlertCircle size={22} />

            <h2 className="font-semibold">
              Não foi possível carregar as metas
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
        </div>
      ) : carregando ? (
        <div
          role="status"
          aria-label="Carregando metas"
          className="grid gap-4 md:grid-cols-2 xl:grid-cols-3"
        >
          {Array.from({ length: 3 }, (_, i) => (
            <div
              key={i}
              className="h-64 animate-pulse rounded-xl border border-border bg-surface"
            />
          ))}
        </div>
      ) : metas.length === 0 ? (
        <section className="rounded-xl border border-border bg-surface px-6 py-16 text-center">
          <Target
            size={48}
            className="mx-auto mb-5 text-primary"
            aria-hidden="true"
          />

          <h2 className="text-xl font-semibold">
            Nenhuma meta cadastrada
          </h2>

          <p className="mx-auto mt-2 max-w-md text-sm text-muted">
            Crie seu primeiro objetivo de aprendizado
            e comece a acompanhar sua evolução.
          </p>

          <Button
            className="mt-6"
            onClick={abrirCadastro}
          >
            <Plus size={18} />
            Criar primeira meta
          </Button>
        </section>
      ) : metasFiltradas.length === 0 ? (
        <section className="rounded-xl border border-border bg-surface p-12 text-center">
          <Search
            size={38}
            className="mx-auto mb-4 text-muted"
          />

          <h2 className="font-semibold">
            Nenhuma meta encontrada
          </h2>

          <p className="mt-2 text-sm text-muted">
            Tente alterar os filtros da pesquisa.
          </p>

          <Button
            variant="secondary"
            className="mt-5"
            onClick={() => {
              setPesquisa('')
              setPrioridade('TODAS')
            }}
          >
            Limpar filtros
          </Button>
        </section>
      ) : (
        <>
          <p className="text-sm text-muted">
            Exibindo {metasFiltradas.length} de{' '}
            {metas.length} metas
          </p>

          <section
            aria-label="Metas cadastradas"
            className="grid gap-4 md:grid-cols-2 xl:grid-cols-3"
          >
            {metasFiltradas.map((meta) => (
              <MetaCard
                key={meta.id}
                meta={meta}
                onEditar={abrirEdicao}
                onExcluir={setMetaExcluindo}
              />
            ))}
          </section>
        </>
      )}

      <Modal
        aberto={formAberto}
        titulo={metaEditando ? 'Editar meta' : 'Nova meta'}
        descricao={
          metaEditando
            ? 'Atualize seu objetivo de aprendizado.'
            : 'Defina um novo objetivo de aprendizado.'
        }
        onClose={fecharFormulario}
        bloqueado={salvando}
      >
        {formAberto && (
          erroCatalogos ? (
            <div role="alert" className="space-y-4">
              <p className="text-sm text-danger">
                {getApiError(erroCatalogos)}
              </p>

              <Button
                onClick={() => void atualizarCatalogos()}
              >
                Tentar novamente
              </Button>
            </div>
          ) : carregandoCatalogos ? (
            <div
              role="status"
              className="flex items-center justify-center gap-3 py-10 text-muted"
            >
              <LoaderCircle
                size={22}
                className="animate-spin"
              />

              Carregando categorias e tecnologias...
            </div>
          ) : (
            <MetaForm
              key={metaEditando?.id ?? 'nova'}
              meta={metaEditando}
              categorias={categorias}
              tecnologias={tecnologias}
              salvando={salvando}
              onSalvar={salvar}
              onCancelar={fecharFormulario}
            />
          )
        )}
      </Modal>

      <ConfirmDialog
        aberto={Boolean(metaExcluindo)}
        titulo="Excluir meta"
        mensagem={`Tem certeza de que deseja excluir a meta "${metaExcluindo?.titulo ?? ''}"? Todas as tarefas vinculadas também serão excluídas. Esta ação não poderá ser desfeita.`}
        carregando={excluindo}
        onCancelar={() => setMetaExcluindo(null)}
        onConfirmar={() => void confirmarExclusao()}
      />
    </div>
  )
}
