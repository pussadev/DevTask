
import { LoaderCircle } from 'lucide-react'

interface LoadingScreenProps {
  mensagem?: string
}

export function LoadingScreen({
  mensagem = 'Carregando...',
}: LoadingScreenProps) {
  return (
    <main className="flex min-h-screen items-center justify-center bg-background">
      <div
        role="status"
        aria-live="polite"
        className="flex flex-col items-center gap-4"
      >
        <LoaderCircle
          size={36}
          className="animate-spin text-primary"
          aria-hidden="true"
        />

        <p className="text-sm text-muted">
          {mensagem}
        </p>
      </div>
    </main>
  )
}
