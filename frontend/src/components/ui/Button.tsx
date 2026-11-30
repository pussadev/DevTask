
import { LoaderCircle } from 'lucide-react'

import type {
  ButtonHTMLAttributes,
} from 'react'

interface ButtonProps
  extends ButtonHTMLAttributes<HTMLButtonElement> {
  carregando?: boolean
  variant?: 'primary' | 'secondary' | 'danger'
}

export function Button({
  children,
  carregando = false,
  variant = 'primary',
  disabled,
  className = '',
  type = 'button',
  ...props
}: ButtonProps) {
  const variants = {
    primary:
      'bg-primary-hover text-white hover:bg-blue-700',

    secondary:
      'border border-border bg-surface text-foreground hover:bg-surface-hover',

    danger:
      'bg-red-700 text-white hover:bg-red-800',
  }

  return (
    <button
      {...props}
      type={type}
      disabled={disabled || carregando}
      aria-busy={carregando}
      className={`
        inline-flex min-h-11 items-center justify-center
        gap-2 rounded-lg px-4 py-2.5 text-sm
        font-semibold transition-colors
        disabled:opacity-50
        ${variants[variant]}
        ${className}
      `}
    >
      {carregando && (
        <LoaderCircle
          size={18}
          className="animate-spin"
          aria-hidden="true"
        />
      )}

      {children}
    </button>
  )
}
