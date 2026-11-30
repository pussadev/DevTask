import type { LucideIcon } from 'lucide-react'

interface StatCardProps {
  titulo: string
  valor: string | number
  descricao: string
  icone: LucideIcon
  cor?: string
}

export function StatCard({
  titulo,
  valor,
  descricao,
  icone: Icon,
  cor = 'text-primary',
}: StatCardProps) {
  return (
    <article className="rounded-xl border border-border bg-surface p-5">
      <div className="flex items-center justify-between gap-3">
        <p className="text-sm font-medium text-muted">
          {titulo}
        </p>

        <Icon
          size={22}
          className={cor}
          aria-hidden="true"
        />
      </div>

      <p className="mt-4 text-3xl font-bold tracking-tight">
        {valor}
      </p>

      <p className="mt-2 text-xs text-muted">
        {descricao}
      </p>
    </article>
  )
}
