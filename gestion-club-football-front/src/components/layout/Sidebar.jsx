// Sidebar : barre de navigation a gauche, fixe.
// Liste de liens vers les pages principales.

import {
  Drawer,
  List,
  ListItem,
  ListItemButton,
  ListItemIcon,
  ListItemText,
  Toolbar,
  Box,
} from '@mui/material'
import DashboardIcon from '@mui/icons-material/Dashboard'
import GroupIcon from '@mui/icons-material/Group'
import ShieldIcon from '@mui/icons-material/Shield'
import EventIcon from '@mui/icons-material/Event'
import SwapHorizIcon from '@mui/icons-material/SwapHoriz'

// useLocation -> savoir quelle URL est active (pour highlight le lien actif).
// useNavigate -> changer de page sans recharger.
import { useLocation, useNavigate } from 'react-router-dom'

// Largeur de la sidebar. Constante reutilisee dans Layout pour decaler le contenu.
const DRAWER_WIDTH = 240

// Liste des entrees de menu. Tableau d'objets -> facile a modifier/etendre.
// POURQUOI un tableau ? Pour eviter de copier-coller le meme JSX 5 fois.
const menuItems = [
  { label: 'Dashboard', path: '/', icon: <DashboardIcon /> },
  { label: 'Joueurs', path: '/joueurs', icon: <GroupIcon /> },
  { label: 'Equipes', path: '/equipes', icon: <ShieldIcon /> },
  { label: 'Matchs', path: '/matchs', icon: <EventIcon /> },
  { label: 'Transferts', path: '/transferts', icon: <SwapHorizIcon /> },
]

export default function Sidebar() {
  const location = useLocation()
  const navigate = useNavigate()

  return (
    // Drawer en variant="permanent" = sidebar TOUJOURS visible (pas un menu qui s'ouvre).
    // Pour mobile on changera plus tard si besoin.
    <Drawer
      variant="permanent"
      sx={{
        width: DRAWER_WIDTH,
        flexShrink: 0,
        // sx imbrique : "& .MuiDrawer-paper" cible la div interne MUI du Drawer.
        '& .MuiDrawer-paper': {
          width: DRAWER_WIDTH,
          boxSizing: 'border-box',
        },
      }}
    >
      {/* Toolbar vide : sert juste de SPACER pour pousser le contenu sous la Navbar fixe.
          POURQUOI ? La Navbar a une hauteur Toolbar, sans cet espace les liens seraient caches dessous. */}
      <Toolbar />
      <Box sx={{ overflow: 'auto' }}>
        <List>
          {/* On boucle sur menuItems pour creer un ListItem pour chacun.
              POURQUOI une key={item.path} ? React l'utilise pour identifier chaque element
              quand la liste change ; sans key, il refait tout le rendu. */}
          {menuItems.map((item) => {
            const isActive = location.pathname === item.path
            return (
              <ListItem key={item.path} disablePadding>
                <ListItemButton
                  selected={isActive}
                  onClick={() => navigate(item.path)}
                >
                  <ListItemIcon>{item.icon}</ListItemIcon>
                  <ListItemText primary={item.label} />
                </ListItemButton>
              </ListItem>
            )
          })}
        </List>
      </Box>
    </Drawer>
  )
}

// On exporte la largeur pour que Layout l'utilise (DRY).
export { DRAWER_WIDTH }
