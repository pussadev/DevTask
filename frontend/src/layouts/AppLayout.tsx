import { useEffect, useRef, useState } from 'react'
import {
  Code2, LayoutDashboard, Target, ListTodo, ListOrdered,
  Search, UserCircle, LogOut, Menu, X, CircleHelp,
} from 'lucide-react'
import { NavLink, Outlet } from 'react-router-dom'
import { toast } from 'sonner'
import { useAuth } from '../hooks/useAuth'

const navegacao = [
  { titulo: 'Dashboard', rota: '/dashboard', icone: LayoutDashboard },
  { titulo: 'Minhas metas', rota: '/metas', icone: Target },
  { titulo: 'Tarefas', rota: '/tarefas', icone: ListTodo },
  { titulo: 'Fila de estudos', rota: '/fila', icone: ListOrdered },
  { titulo: 'Busca e ordenação', rota: '/busca', icone: Search },
  { titulo: 'Meu perfil', rota: '/perfil', icone: UserCircle },
  { titulo: 'Ajuda', rota: '/ajuda', icone: CircleHelp },
]

export function AppLayout() {
  const { usuario, logout } = useAuth()
  const [menuAberto, setMenuAberto] = useState(false)
  const menuRef = useRef<HTMLDialogElement>(null)
  const inicial = usuario?.nome.charAt(0).toUpperCase()

  useEffect(() => {
    const media = window.matchMedia('(min-width: 1024px)')
    function ajustarMenu() {
      if (media.matches && menuRef.current?.open) {
        menuRef.current.close()
      }
    }
    media.addEventListener('change', ajustarMenu)
    return () => media.removeEventListener('change', ajustarMenu)
  }, [])

  function abrirMenu() {
    const menu = menuRef.current
    if (menu && !menu.open) {
      menu.showModal()
      setMenuAberto(true)
    }
  }

  function fecharMenu() {
    menuRef.current?.close()
    setMenuAberto(false)
  }

  function sair() {
    fecharMenu()
    logout()
    toast.success('Sessão encerrada com sucesso.')
  }

  function conteudoMenu(mobile: boolean) {
    return (
      <>
        <div className="flex h-20 shrink-0 items-center justify-between px-5">
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-primary-hover p-2.5 text-white">
              <Code2 size={24} aria-hidden="true" />
            </div>
            <span className="text-xl font-bold">
              Dev<span className="text-primary">Task</span>
            </span>
          </div>
          {mobile && (
            <button type="button" aria-label="Fechar menu" onClick={fecharMenu}
              className="flex size-11 items-center justify-center rounded-lg text-muted hover:bg-surface-hover">
              <X size={22} aria-hidden="true" />
            </button>
          )}
        </div>
        <nav aria-label="Menu principal" className="min-h-0 flex-1 overflow-y-auto px-3 py-4">
          <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-muted">Gerenciamento</p>
          <div className="space-y-1">
            {navegacao.map(({ titulo, rota, icone: Icon }) => (
              <NavLink key={rota} to={rota} onClick={mobile ? fecharMenu : undefined}
                className={({ isActive }) => `flex min-h-11 items-center gap-3 rounded-lg px-3 py-3 text-sm font-medium transition-colors ${isActive ? 'bg-primary/15 text-blue-400' : 'text-muted hover:bg-surface-hover hover:text-foreground'}`}>
                <Icon size={19} aria-hidden="true" />{titulo}
              </NavLink>
            ))}
          </div>
        </nav>
        <div className="shrink-0 border-t border-border p-4">
          <div className="mb-4 flex items-center gap-3">
            <div className="flex size-10 shrink-0 items-center justify-center rounded-full bg-primary-hover font-semibold text-white" aria-hidden="true">{inicial}</div>
            <div className="min-w-0">
              <p className="truncate text-sm font-medium">{usuario?.nome}</p>
              <p className="truncate text-xs text-muted">{usuario?.email}</p>
            </div>
          </div>
          <button type="button" onClick={sair} className="flex min-h-11 w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm text-muted transition-colors hover:bg-danger/10 hover:text-red-400">
            <LogOut size={18} aria-hidden="true" />Sair da conta
          </button>
        </div>
      </>
    )
  }

  return (
    <div className="min-h-screen bg-background">
      <a href="#conteudo-principal" className="sr-only focus:not-sr-only focus:fixed focus:left-4 focus:top-4 focus:z-50 focus:rounded-lg focus:bg-primary-hover focus:p-3 focus:text-white">Pular para o conteúdo principal</a>
      <aside className="fixed inset-y-0 left-0 z-40 hidden w-64 flex-col border-r border-border bg-surface lg:flex">
        {conteudoMenu(false)}
      </aside>
      <dialog ref={menuRef} id="menu-lateral" aria-label="Menu de navegação"
        onClose={() => setMenuAberto(false)}
        onClick={(event) => { if (event.target === event.currentTarget) fecharMenu() }}
        className="fixed inset-y-0 left-0 m-0 h-dvh max-h-none w-72 max-w-[90vw] border-r border-border bg-surface p-0 text-foreground backdrop:bg-black/60">
        <div className="flex h-full flex-col">{conteudoMenu(true)}</div>
      </dialog>
      <div className="min-w-0 lg:pl-64">
        <header className="flex min-h-16 items-center justify-between gap-3 border-b border-border bg-surface px-4 sm:px-8">
          <div className="flex min-w-0 items-center gap-2">
            <button type="button" aria-label="Abrir menu" aria-expanded={menuAberto} aria-controls="menu-lateral" onClick={abrirMenu}
              className="flex size-11 shrink-0 items-center justify-center rounded-lg text-muted hover:bg-surface-hover lg:hidden">
              <Menu size={24} aria-hidden="true" />
            </button>
            <span className="text-sm text-muted">Ambiente de estudos</span>
          </div>
          <NavLink to="/perfil" aria-label="Meu perfil" className="flex size-11 shrink-0 items-center justify-center rounded-full bg-primary-hover text-sm font-semibold text-white">{inicial}</NavLink>
        </header>
        <main id="conteudo-principal" tabIndex={-1} className="mx-auto min-w-0 max-w-7xl p-4 sm:p-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
