// ErrorBoundary : intercepte les erreurs des composants enfants et affiche un fallback.
//
// IMPORTANT : c'est l'UNIQUE cas en React moderne ou on doit utiliser une classe.
// Les hooks (useState, useEffect...) ne peuvent PAS implementer cette API specifique.
//
// Methodes cles :
//   - getDerivedStateFromError : declenche le passage en mode "erreur" (statique)
//   - componentDidCatch        : pour logger / envoyer a un service de monitoring

import { Component } from 'react'
import { Box, Typography, Button, Paper, Alert } from '@mui/material'
import RefreshIcon from '@mui/icons-material/Refresh'

class ErrorBoundary extends Component {
  // Etat local : hasError + le message a afficher.
  constructor(props) {
    super(props)
    this.state = { hasError: false, error: null }
  }

  // Methode statique React : appelee QUAND un enfant throw.
  // Elle DOIT retourner le nouveau state pour declencher le re-render.
  static getDerivedStateFromError(error) {
    return { hasError: true, error }
  }

  // Hook de cycle de vie : appele apres l'erreur, pour les effets de bord (log).
  // En prod on enverrait l'erreur a Sentry / Datadog ici.
  componentDidCatch(error, errorInfo) {
    console.error('ErrorBoundary a attrape une erreur :', error, errorInfo)
  }

  // Reset : permet de "redonner une chance" sans recharger toute la page.
  handleReset = () => {
    this.setState({ hasError: false, error: null })
  }

  render() {
    if (this.state.hasError) {
      return (
        <Box
          sx={{
            minHeight: '60vh',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            p: 2,
          }}
        >
          <Paper sx={{ p: 4, maxWidth: 520, textAlign: 'center' }} elevation={3}>
            <Typography variant="h1" sx={{ mb: 2, fontSize: '2rem' }}>
              Oops ! Une erreur est survenue.
            </Typography>
            <Typography sx={{ mb: 3, color: 'text.secondary' }}>
              Quelque chose s'est mal passe. Tu peux essayer de recharger ou de retenter.
            </Typography>

            {/* Detail de l'erreur en mode dev pour aider au debug. En prod, on cacherait ce bloc. */}
            {this.state.error && (
              <Alert severity="error" sx={{ mb: 3, textAlign: 'left' }}>
                <Typography variant="caption" component="pre" sx={{ whiteSpace: 'pre-wrap' }}>
                  {this.state.error.toString()}
                </Typography>
              </Alert>
            )}

            <Box sx={{ display: 'flex', gap: 2, justifyContent: 'center' }}>
              <Button
                variant="outlined"
                onClick={() => window.location.reload()}
                startIcon={<RefreshIcon />}
              >
                Recharger la page
              </Button>
              <Button variant="contained" onClick={this.handleReset}>
                Reessayer
              </Button>
            </Box>
          </Paper>
        </Box>
      )
    }

    // Pas d'erreur : on rend simplement les enfants.
    return this.props.children
  }
}

export default ErrorBoundary
