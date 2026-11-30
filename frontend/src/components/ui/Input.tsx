import { useId, useState } from 'react'

import {
  Eye,
  EyeOff,
} from 'lucide-react'

import type {
  InputHTMLAttributes,
  ReactNode,
  Ref,
} from 'react'

interface InputProps
  extends InputHTMLAttributes<HTMLInputElement> {
  label: string
  erro?: string
  icone?: ReactNode
  ref?: Ref<HTMLInputElement>
}

export function Input({
  label,
  erro,
  icone,
  type = 'text',
  id,
  className = '',
  ref,
  'aria-describedby': descricaoExterna,
  ...props
}: InputProps) {
  const generatedId = useId()

  const inputId = id ?? generatedId

  const [mostrarSenha, setMostrarSenha] =
    useState(false)

  const campoSenha = type === 'password'

  return (
    <div className="space-y-2">
      <label
        htmlFor={inputId}
        className="block text-sm font-medium"
      >
        {label}
      </label>

      <div className="relative">
        {icone && (
          <span
            aria-hidden="true"
            className="pointer-events-none absolute inset-y-0 left-3 flex items-center text-muted"
          >
            {icone}
          </span>
        )}

        <input
          {...props}
          ref={ref}
          id={inputId}
          type={
            campoSenha && mostrarSenha
              ? 'text'
              : type
          }
          aria-invalid={Boolean(erro)}
          aria-describedby={
            [descricaoExterna, erro ? `${inputId}-erro` : undefined]
              .filter(Boolean).join(' ') || undefined
          }
          className={`
            min-h-11 w-full rounded-lg border
            bg-background px-3 py-2.5 text-base sm:text-sm
            text-foreground placeholder:text-muted
            transition-colors
            disabled:opacity-50
            ${icone ? 'pl-10' : ''}
            ${campoSenha ? 'pr-11' : ''}
            ${erro
              ? 'border-danger'
              : 'border-border focus:border-primary'}
            ${className}
          `}
        />

        {campoSenha && (
          <button
            type="button"
            disabled={props.disabled}
            onClick={() =>
              setMostrarSenha((atual) => !atual)
            }
            aria-pressed={mostrarSenha}
            aria-label={
              mostrarSenha
                ? 'Ocultar senha'
                : 'Mostrar senha'
            }
            className="absolute inset-y-0 right-0 flex w-11 items-center justify-center rounded-lg text-muted hover:text-foreground"
          >
            {mostrarSenha
              ? <EyeOff size={18} />
              : <Eye size={18} />}
          </button>
        )}
      </div>

      {erro && (
        <p
          id={`${inputId}-erro`}
          role="alert"
          className="text-sm text-danger"
        >
          {erro}
        </p>
      )}
    </div>
  )
}
