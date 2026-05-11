// Layout : assemble Navbar + Sidebar + zone de contenu (Outlet).
//
// CONCEPT IMPORTANT : <Outlet />
// Quand on declare une route comme route "parente" dans App.jsx, ses enfants sont rendus
// a l'emplacement de <Outlet />. Resultat : Navbar et Sidebar sont rendues UNE SEULE FOIS,
// et seul le contenu central change quand l'URL change.

import { Box, Toolbar } from '@mui/material'
import { Outlet } from 'react-router-dom'

import Navbar from './Navbar'
import Sidebar, { DRAWER_WIDTH } from './Sidebar'

export default function Layout() {
  return ( 
    <Box sx={{ display: 'flex' }}>
      {/* La Navbar est en position="fixed" -> elle ne participe pas au flex flow. */}
      <Navbar /> 

      {/* La Sidebar est en variant="permanent" -> elle prend DRAWER_WIDTH a gauche. */}
      <Sidebar />

      {/* Zone de contenu : flexGrow=1 prend toute la place restante.
          p=3 : padding 24px tout autour pour que le contenu ne colle pas aux bords.
          width: calc(100% - DRAWER_WIDTH) : on retire la largeur de la sidebar. */}
      <Box
        component="main"
        sx={{
          flexGrow: 1,
          p: 3,
          width: { sm: `calc(100% - ${DRAWER_WIDTH}px)` },
        }}
      >
        {/* Spacer Toolbar : meme principe que dans Sidebar, pousse le contenu sous la Navbar. */}
        <Toolbar />

        {/* C'est ICI que la page courante (Dashboard, Joueurs...) sera rendue. */}
        <Outlet />
      </Box>
    </Box>
  )
}
