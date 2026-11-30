
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { Save } from 'lucide-react'

import { Button } from '../ui/Button'
import { Input } from '../ui/Input'

import {
  tarefaCadastroSchema,
  type TarefaCadastroFormData,
} from '../../schemas/tarefa.schema'

import type {
  Meta,
  Tarefa,
} from '../../types/api'

interface TarefaFormProps {
  tarefa?: Tarefa
  metas: Meta[]
  metaIdInicial?: number
  salvando: boolean
  onSalvar: (
    dados: TarefaCadastroFormData,
  ) => Promise<void>
  onCancelar: () => void
}

export function TarefaForm({
  tarefa,
  metas,
  metaIdInicial,
  salvando,
  onSalvar,
  onCancelar,
}: TarefaFormProps) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<TarefaCadastroFormData>({
    resolver: zodResolver(tarefaCadastroSchema),

    defaultValues: {
      metaId:
        tarefa?.metaId ??
        metaIdInicial ??
        0,

      titulo: tarefa?.titulo ?? '',
      prazo: tarefa?.prazo ?? '',
      status: tarefa?.status ?? 'PENDENTE',
      minutos: tarefa?.minutos ?? 0,
    },
  })

  const estiloSelect = `
    min-h-11 w-full rounded-lg
    border border-border bg-background
    px-3 py-2.5 text-sm text-foreground
    disabled:opacity-50
  `

  async function enviar(
    dados: TarefaCadastroFormData,
  ) {
    try {
      await onSalvar(dados)
    } catch {
      // O hook apresenta a mensagem de erro.
    }
  }

  return (
    <form
      noValidate
      onSubmit={handleSubmit(enviar)}
      className="space-y-5"
    >
      <div className="space-y-2">
        <label
          htmlFor="tarefa-meta"
          className="block text-sm font-medium"
        >
          Meta vinculada
        </label>

        {tarefa ? (
          <>
            <input
              type="hidden"
              {...register('metaId', {
                valueAsNumber: true,
              })}
            />

            <div
              id="tarefa-meta"
              className={estiloSelect}
            >
              {metas.find(
                (meta) => meta.id === tarefa.metaId,
              )?.titulo ?? 'Meta vinculada'}
            </div>

            <p className="text-xs text-muted">
              A meta vinculada não pode ser alterada.
            </p>
          </>
        ) : (
          <select
            id="tarefa-meta"
            disabled={salvando}
            aria-invalid={Boolean(errors.metaId)}
            aria-describedby={
              errors.metaId
                ? 'tarefa-meta-erro'
                : undefined
            }
            className={estiloSelect}
            {...register('metaId', {
              valueAsNumber: true,
            })}
          >
            <option value={0}>
              Selecione uma meta
            </option>

            {metas.map((meta) => (
              <option
                key={meta.id}
                value={meta.id}
              >
                {meta.titulo}
              </option>
            ))}
          </select>
        )}

        {errors.metaId && (
          <p
            id="tarefa-meta-erro"
            role="alert"
            className="text-sm text-danger"
          >
            {errors.metaId.message}
          </p>
        )}
      </div>

      <Input
        label="Título da tarefa"
        placeholder="Ex.: Estudar classes e objetos"
        maxLength={120}
        erro={errors.titulo?.message}
        disabled={salvando}
        {...register('titulo')}
      />

      <Input
        label="Prazo"
        type="date"
        erro={errors.prazo?.message}
        disabled={salvando}
        {...register('prazo')}
      />

      <div className="space-y-2">
        <label
          htmlFor="tarefa-status"
          className="block text-sm font-medium"
        >
          Status
        </label>

        <select
          id="tarefa-status"
          disabled={salvando}
          aria-invalid={Boolean(errors.status)}
          className={estiloSelect}
          {...register('status')}
        >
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

        {errors.status && (
          <p role="alert" className="text-sm text-danger">
            {errors.status.message}
          </p>
        )}
      </div>

      <div className="space-y-2">
        <Input
          label="Tempo de estudo (minutos)"
          type="number"
          min={0}
          step={1}
          placeholder="0"
          erro={errors.minutos?.message}
          disabled={salvando}
          {...register('minutos', {
            valueAsNumber: true,
          })}
        />

        <p className="text-xs text-muted">
          Informe o tempo total dedicado a esta tarefa.
        </p>
      </div>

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
        >
          {!salvando && (
            <Save size={17} aria-hidden="true" />
          )}

          {salvando
            ? 'Salvando...'
            : 'Salvar tarefa'}
        </Button>
      </div>
    </form>
  )
}
