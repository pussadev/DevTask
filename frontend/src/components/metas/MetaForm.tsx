
import { Controller, useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Save } from 'lucide-react'

import { Button } from '../ui/Button'
import { Input } from '../ui/Input'

import {
  metaSchema,
  type MetaFormInput,
  type MetaFormData,
} from '../../schemas/meta.schema'

import type {
  Meta,
  Categoria,
  Tecnologia,
} from '../../types/api'

interface MetaFormProps {
  meta?: Meta
  categorias: Categoria[]
  tecnologias: Tecnologia[]
  salvando: boolean
  onSalvar: (dados: MetaFormData) => Promise<void>
  onCancelar: () => void
}

export function MetaForm({
  meta,
  categorias,
  tecnologias,
  salvando,
  onSalvar,
  onCancelar,
}: MetaFormProps) {
  const {
    register,
    control,
    handleSubmit,
    formState: { errors },
  } = useForm<MetaFormInput, unknown, MetaFormData>({
    resolver: zodResolver(metaSchema),

    defaultValues: {
      titulo: meta?.titulo ?? '',
      categoriaId: meta?.categoria.id ?? 0,
      prazo: meta?.prazo ?? '',
      prioridade: meta?.prioridade ?? 2,
      tecnologiaIds:
        meta?.tecnologias.map((item) => item.id) ?? [],
    },
  })

  const estiloSelect = `
    min-h-11 w-full rounded-lg border
    border-border bg-background px-3 py-2.5
    text-sm text-foreground
    disabled:opacity-50
  `

  async function enviar(dados: MetaFormData) {
    try {
      await onSalvar(dados)
    } catch {
      // O hook apresenta a mensagem de erro da API.
    }
  }

  return (
    <form
      noValidate
      onSubmit={handleSubmit(enviar)}
      className="space-y-5"
    >
      <Input
        label="Título da meta"
        placeholder="Ex.: Aprender Java"
        maxLength={120}
        erro={errors.titulo?.message}
        disabled={salvando}
        {...register('titulo')}
      />

      <div className="space-y-2">
        <label
          htmlFor="meta-categoria"
          className="block text-sm font-medium"
        >
          Categoria
        </label>

        <select
          id="meta-categoria"
          disabled={salvando}
          aria-invalid={Boolean(errors.categoriaId)}
          aria-describedby={
            errors.categoriaId
              ? 'meta-categoria-erro'
              : undefined
          }
          className={estiloSelect}
          {...register('categoriaId', {
            valueAsNumber: true,
          })}
        >
          <option value={0}>
            Selecione uma categoria
          </option>

          {categorias.map((categoria) => (
            <option
              key={categoria.id}
              value={categoria.id}
            >
              {categoria.nome}
            </option>
          ))}
        </select>

        {errors.categoriaId && (
          <p
            id="meta-categoria-erro"
            role="alert"
            className="text-sm text-danger"
          >
            {errors.categoriaId.message}
          </p>
        )}
      </div>

      <div className="grid gap-4 sm:grid-cols-2">
        <Input
          label="Prazo"
          type="date"
          erro={errors.prazo?.message}
          disabled={salvando}
          {...register('prazo')}
        />

        <div className="space-y-2">
          <label
            htmlFor="meta-prioridade"
            className="block text-sm font-medium"
          >
            Prioridade
          </label>

          <select
            id="meta-prioridade"
            disabled={salvando}
            aria-invalid={Boolean(errors.prioridade)}
            className={estiloSelect}
            {...register('prioridade', {
              valueAsNumber: true,
            })}
          >
            <option value={1}>Baixa</option>
            <option value={2}>Média</option>
            <option value={3}>Alta</option>
          </select>

          {errors.prioridade && (
            <p role="alert" className="text-sm text-danger">
              {errors.prioridade.message}
            </p>
          )}
        </div>
      </div>

      <fieldset
        disabled={salvando}
        className="space-y-3"
      >
        <legend className="text-sm font-medium">
          Tecnologias
        </legend>

        <p className="text-xs text-muted">
          Selecione as tecnologias relacionadas à meta.
          Este campo é opcional.
        </p>

        <Controller
          name="tecnologiaIds"
          control={control}
          render={({ field }) => {
            const selecionadas = (field.value ?? []).map(Number)

            return (
              <div className="grid gap-2 sm:grid-cols-2">
                {tecnologias.map((tecnologia) => (
                  <label
                    key={tecnologia.id}
                    className="
                      flex cursor-pointer items-center
                      gap-3 rounded-lg border border-border
                      bg-background p-3 text-sm
                    "
                  >
                    <input
                      type="checkbox"
                      name={field.name}
                      value={tecnologia.id}
                      checked={selecionadas.includes(
                        tecnologia.id,
                      )}
                      onBlur={field.onBlur}
                      onChange={(event) => {
                        const novosIds = event.target.checked
                          ? [...selecionadas, tecnologia.id]
                          : selecionadas.filter(
                              (id) => id !== tecnologia.id,
                            )

                        field.onChange(novosIds)
                      }}
                      className="size-4 accent-blue-600"
                    />

                    {tecnologia.nome}
                  </label>
                ))}

                {tecnologias.length === 0 && (
                  <p className="text-sm text-muted">
                    Nenhuma tecnologia disponível.
                  </p>
                )}
              </div>
            )
          }}
        />

        {errors.tecnologiaIds && (
          <p role="alert" className="text-sm text-danger">
            Verifique as tecnologias selecionadas.
          </p>
        )}
      </fieldset>

      <div className="flex flex-wrap justify-end gap-3 border-t border-border pt-5">
        <Button
          type="button"
          variant="secondary"
          disabled={salvando}
          onClick={onCancelar}
        >
          Cancelar
        </Button>

        <Button
          type="submit"
          carregando={salvando}
          disabled={salvando}
        >
          {!salvando && (
            <Save size={17} aria-hidden="true" />
          )}

          {salvando ? 'Salvando...' : 'Salvar meta'}
        </Button>
      </div>
    </form>
  )
}
