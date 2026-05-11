// ProtectedRoute : garde-fou pour les routes qui demandent d'etre connecte.
//
// Usage :
//   <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
//     <Route path="/joueurs" element={<Joueurs />} />
//   </Route>
//
// Si l'utilisateur n'est PAS connecte, on affiche un ecran d'accueil avec bouton login.
// Si connecte, on rend simplement les enfants.

import { Box, Typography, Button, Paper } from '@mui/material'
import SportsSoccerIcon from '@mui/icons-material/SportsSoccer'
import LoginIcon from '@mui/icons-material/Login'

import { useAuth } from '../../context/AuthContext'

export default function ProtectedRoute({ children }) {
  const { authenticated, login } = useAuth()
        
  // Cas 1 : connecte -> on laisse passer.
  // POURQUOI un "early return" ? Plus lisible que de tout mettre dans un if/else.
  if (authenticated) {   
    return children         
  }                                                                         

  // Cas 2 : pas connecte -> ecran d'accueil avec bouton de login.
  // POURQUOI ne pas rediriger automatiquement vers Keycloak ?
  // -> Meilleure UX : l'user voit qu'il est sur le bon site avant la redirection.
  return (
    <Box
      sx={{
        minHeight: '100vh',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        background: 'linear-gradient(135deg, #2e7d32 0%, #1b5e20 100%)',
        p: 2,
      }} 
    >
      {/* Paper = "carte" MUI avec ombre. elevation=8 -> ombre marquee. */}
      <Paper sx={{ p: 4, maxWidth: 420, textAlign: 'center' }} elevation={8}>
        <SportsSoccerIcon sx={{ fontSize: 64, color: 'primary.main', mb: 2 }} />
        <Typography variant="h1" sx={{ mb: 1 }}>
          Gestion Club Football
        </Typography>
        <Typography sx={{ mb: 3, color: 'text.secondary' }}>
          Connectez-vous pour acceder a l'application.
        </Typography>
        <Button
          variant="contained"
          size="large"
          startIcon={<LoginIcon />}
          onClick={login}
        >
          Se connecter
        </Button>
      </Paper>
    </Box>
  )
}
