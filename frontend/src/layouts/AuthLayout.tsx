
import { Code2 } from 'lucide-react'
import { Outlet } from 'react-router-dom'

export function AuthLayout() {
  return (
    <main className="flex min-h-screen items-center justify-center bg-background px-4 py-10">
      <div className="w-full max-w-md">
        <header className="mb-8 text-center">
          <div className="mx-auto mb-4 flex size-14 items-center justify-center rounded-2xl bg-primary-hover text-white">
            <Code2 size={30} aria-hidden="true" />
          </div>

          <p className="text-3xl font-bold tracking-tight">
            Dev<span className="text-primary">Task</span>
          </p>

          <p className="mt-2 text-sm text-muted">
            Transforme seus estudos em conquistas.
          </p>
        </header>

        <section className="rounded-2xl border border-border bg-surface p-6 shadow-xl sm:p-8">
          <Outlet />
        </section>

        <footer className="mt-8 text-center text-xs text-muted">
          DevTask · Projeto Integrador de ADS
        </footer>
      </div>
    </main>
  )
}
