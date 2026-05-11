// Navbar : barre fixe en haut.
// - Titre de l'app + icone foot a gauche.
// - Bloc utilisateur a droite : nom + bouton login/logout.

import {
  AppBar,
  Toolbar,
  Typography,
  Box,
  Button,
  Chip,
} from '@mui/material'
import SportsSoccerIcon from '@mui/icons-material/SportsSoccer'
import LogoutIcon from '@mui/icons-material/Logout'
import LoginIcon from '@mui/icons-material/Login'

import { useAuth } from '../../context/AuthContext'

export default function Navbar() {
  // On consomme le contexte d'auth pour afficher le nom + login/logout.
  const { authenticated, username, isAdmin, login, logout } = useAuth()

  return (
    // AppBar = la barre fixe en haut. position="fixed" la fait flotter au-dessus du contenu.
    // sx={...} = systeme de styles MUI (alternative a CSS classique).
    // zIndex theme.zIndex.drawer + 1 -> la Navbar passe au-dessus de la Sidebar.
    <AppBar
      position="fixed"
      sx={{ zIndex: (theme) => theme.zIndex.drawer + 1 }}
    >
      <Toolbar>
        {/* Bloc gauche : icone + titre */}
        <SportsSoccerIcon sx={{ mr: 1 }} />
        <Typography variant="h6" noWrap>
          Gestion Club Football
        </Typography>

        {/* Box flex avec flexGrow=1 -> "espaceur" qui pousse le bloc utilisateur a droite. */}
        <Box sx={{ flexGrow: 1 }} />

        {/* Bloc droit : conditionnel selon l'authentification. */}
        {authenticated ? (
          // gap=2 : espace de 16px entre les enfants. alignItems="center" : alignement vertical.
          <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
            <Typography variant="body2">{username}</Typography>
            {/* Chip = petit badge. On affiche le role pour que l'user voie ce qu'il peut faire. */}
            <Chip
              label={isAdmin ? 'ADMIN' : 'USER'}
              size="small"
              color={isAdmin ? 'warning' : 'default'}
            />
            <Button
              color="inherit"
              startIcon={<LogoutIcon />}
              onClick={logout}
            >
              Deconnexion
            </Button>
          </Box>
        ) : (
          <Button
            color="inherit"
            startIcon={<LoginIcon />}
            onClick={login}
          >
            Connexion
          </Button>
        )}
      </Toolbar>
    </AppBar>
  )
}
