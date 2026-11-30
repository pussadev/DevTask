
import { AlertTriangle } from 'lucide-react'

import { Modal } from './Modal'
import { Button } from './Button'

interface ConfirmDialogProps {
  aberto: boolean
  titulo: string
  mensagem: string
  carregando?: boolean
  onCancelar: () => void
  onConfirmar: () => void
}

export function ConfirmDialog({
  aberto,
  titulo,
  mensagem,
  carregando = false,
  onCancelar,
  onConfirmar,
}: ConfirmDialogProps) {
  return (
    <Modal
      aberto={aberto}
      titulo={titulo}
      onClose={onCancelar}
      bloqueado={carregando}
    >
      <div className="flex items-start gap-4">
        <div className="rounded-xl bg-red-500/10 p-3">
          <AlertTriangle
            size={26}
            className="text-red-400"
            aria-hidden="true"
          />
        </div>

        <p className="text-sm leading-relaxed text-muted">
          {mensagem}
        </p>
      </div>

      <div className="mt-7 flex flex-wrap justify-end gap-3">
        <Button
          variant="secondary"
          disabled={carregando}
          onClick={onCancelar}
        >
          Cancelar
        </Button>

        <Button
          variant="danger"
          carregando={carregando}
          onClick={onConfirmar}
        >
          {carregando ? 'Excluindo...' : 'Excluir'}
        </Button>
      </div>
    </Modal>
  )
}
