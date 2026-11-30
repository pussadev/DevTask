import { lazy, Suspense } from 'react'

import {
  Routes,
  Route,
  Navigate,
} from 'react-router-dom'

import { PublicRoute } from './PublicRoute'
import { ProtectedRoute } from './ProtectedRoute'

import { AuthLayout } from '../layouts/AuthLayout'
import { AppLayout } from '../layouts/AppLayout'

import { LoadingScreen } from '../components/shared/LoadingScreen'

const LoginPage = lazy(() =>
  import('../pages/auth/LoginPage').then(
    (module) => ({
      default: module.LoginPage,
    }),
  ),
)

const CadastroPage = lazy(() =>
  import('../pages/auth/CadastroPage').then(
    (module) => ({
      default: module.CadastroPage,
    }),
  ),
)

const DashboardPage = lazy(() =>
  import('../pages/dashboard/DashboardPage').then(
    (module) => ({
      default: module.DashboardPage,
    }),
  ),
)

const MetasPage = lazy(() =>
  import('../pages/metas/MetasPage').then(
    (module) => ({
      default: module.MetasPage,
    }),
  ),
)

const TarefasPage = lazy(() =>
  import('../pages/tarefas/TarefasPage').then(
    (module) => ({
      default: module.TarefasPage,
    }),
  ),
)

const FilaPage = lazy(() =>
  import('../pages/fila/FilaPage').then(
    (module) => ({
      default: module.FilaPage,
    }),
  ),
)

const AlgoritmosPage = lazy(() =>
  import('../pages/busca/AlgoritmosPage').then(
    (module) => ({
      default: module.AlgoritmosPage,
    }),
  ),
)

const PerfilPage = lazy(() =>
  import('../pages/perfil/PerfilPage').then(
    (module) => ({
      default: module.PerfilPage,
    }),
  ),
)

const AjudaPage = lazy(() =>
  import('../pages/ajuda/AjudaPage').then(
    (module) => ({ default: module.AjudaPage }),
  ),
)

export function AppRoutes() {
  return (
    <Suspense
      fallback={
        <LoadingScreen mensagem="Carregando página..." />
      }
    >
      <Routes>
        <Route
          path="/"
          element={<Navigate to="/dashboard" replace />}
        />

        <Route element={<PublicRoute />}>
          <Route element={<AuthLayout />}>
            <Route
              path="/login"
              element={<LoginPage />}
            />

            <Route
              path="/cadastro"
              element={<CadastroPage />}
            />
          </Route>
        </Route>

        <Route element={<ProtectedRoute />}>
          <Route element={<AppLayout />}>
            <Route
              path="/dashboard"
              element={<DashboardPage />}
            />

            <Route
              path="/metas"
              element={<MetasPage />}
            />

            <Route
              path="/tarefas"
              element={<TarefasPage />}
            />

            <Route
              path="/fila"
              element={<FilaPage />}
            />

            <Route
              path="/busca"
              element={<AlgoritmosPage />}
            />

            <Route
              path="/perfil"
              element={<PerfilPage />}
            />

            <Route path="/ajuda" element={<AjudaPage />} />
          </Route>
        </Route>

        <Route
          path="*"
          element={<Navigate to="/dashboard" replace />}
        />
      </Routes>
    </Suspense>
  )
}
