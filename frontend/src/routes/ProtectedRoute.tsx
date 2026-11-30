
import {
  Navigate,
  Outlet,
  useLocation,
} from 'react-router-dom'

import { useAuth } from '../hooks/useAuth'
import { LoadingScreen } from '../components/shared/LoadingScreen'

export function ProtectedRoute() {
  const {
    autenticado,
    carregando,
  } = useAuth()

  const location = useLocation()

  if (carregando) {
    return (
      <LoadingScreen
        mensagem="Verificando sessão..."
      />
    )
  }

  if (!autenticado) {
    return (
      <Navigate
        to="/login"
        replace
        state={{ from: location }}
      />
    )
  }

  return <Outlet />
}
