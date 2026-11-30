import { useEffect, useId, useRef } from 'react'
import type { ReactNode } from 'react'
import { X } from 'lucide-react'

interface ModalProps {
  titulo: string
  descricao?: string
  aberto: boolean
  onClose: () => void
  children: ReactNode
  bloqueado?: boolean
}

export function Modal({
  titulo,
  descricao,
  aberto,
  onClose,
  children,
  bloqueado = false,
}: ModalProps) {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const tituloId = useId()
  const descricaoId = useId()

  useEffect(() => {
    const dialog = dialogRef.current

    if (!dialog) return

    if (aberto && !dialog.open) {
      dialog.showModal()
    }

    if (!aberto && dialog.open) {
      dialog.close()
    }
  }, [aberto])

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby={tituloId}
      aria-describedby={
        descricao ? descricaoId : undefined
      }
      onCancel={(event) => {
        event.preventDefault()

        if (!bloqueado) {
          onClose()
        }
      }}
      className="
        fixed inset-0 m-auto
        max-h-[90dvh] w-[calc(100%_-_2rem)]
        max-w-xl overflow-y-auto rounded-2xl
        border border-border bg-surface
        p-0 text-foreground shadow-2xl
        backdrop:bg-black/70
      "
    >
      <div className="flex items-start justify-between gap-4 border-b border-border p-4 sm:p-6">
        <div>
          <h2
            id={tituloId}
            className="text-xl font-bold"
          >
            {titulo}
          </h2>

          {descricao && (
            <p
              id={descricaoId}
              className="mt-1 text-sm text-muted"
            >
              {descricao}
            </p>
          )}
        </div>

        <button
          type="button"
          aria-label="Fechar janela"
          disabled={bloqueado}
          onClick={onClose}
          className="flex size-11 shrink-0 items-center justify-center rounded-lg text-muted hover:bg-surface-hover disabled:opacity-50"
        >
          <X size={20} aria-hidden="true" />
        </button>
      </div>

      <div className="p-4 sm:p-6">
        {children}
      </div>
    </dialog>
  )
}
