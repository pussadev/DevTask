
import {
  Navigate,
  Outlet,
} from 'react-router-dom'

import { useAuth } from '../hooks/useAuth'
import { LoadingScreen } from '../components/shared/LoadingScreen'

export function PublicRoute() {
  const {
    autenticado,
    carregando,
  } = useAuth()

  if (carregando) {
    return <LoadingScreen />
  }

  if (autenticado) {
    return (
      <Navigate
        to="/dashboard"
        replace
      />
    )
  }

  return <Outlet />
}
