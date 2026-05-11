// Point d'entree de l'app React. Tout ce qui doit ENVELOPPER l'app va ici.
//
// Ordre des providers (de l'exterieur vers l'interieur) :
//   AuthProvider         -> auth en premier (les requetes API en dependent)
//     QueryClientProvider -> cache des requetes
//       ThemeProvider     -> theme MUI
//         CssBaseline     -> reset CSS de MUI
//         BrowserRouter   -> routing
//           App           -> notre app

import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import { ThemeProvider, CssBaseline } from '@mui/material'
import { BrowserRouter } from 'react-router-dom'

import './index.css'
import App from './App.jsx'
import { AuthProvider } from './context/AuthContext.jsx'
import ErrorBoundary from './components/common/ErrorBoundary.jsx'
import theme from './theme.js'

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 60_000,
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
})

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <AuthProvider>
      <QueryClientProvider client={queryClient}>
        <ThemeProvider theme={theme}>
          {/* CssBaseline : applique un reset CSS coherent (margins, fonts, box-sizing).
              Sans ca, les composants MUI s'affichent souvent avec des marges parasites du navigateur. */}
          <CssBaseline />
          <BrowserRouter>
            {/* ErrorBoundary INTERIEUR : place dans le router pour qu'un reset
                garde l'URL et permette de continuer la navigation. */}
            <ErrorBoundary>
              <App />
            </ErrorBoundary>
          </BrowserRouter>
        </ThemeProvider>
      </QueryClientProvider>
    </AuthProvider>
  </StrictMode>,
)
