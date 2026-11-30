
import type { ReactNode } from 'react'

import {
  QueryClientProvider,
} from '@tanstack/react-query'

import { BrowserRouter } from 'react-router-dom'
import { Toaster } from 'sonner'

import { queryClient } from './lib/query-client'
import { AuthProvider } from './contexts/AuthProvider'

interface ProvidersProps {
  children: ReactNode
}

export function Providers({
  children,
}: ProvidersProps) {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <AuthProvider>
          {children}

          <Toaster
            theme="dark"
            position="top-right"
            richColors
            closeButton
            duration={4000}
          />
        </AuthProvider>
      </BrowserRouter>
    </QueryClientProvider>
  )
}
