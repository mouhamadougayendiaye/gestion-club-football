// Theme MUI partage par toute l'app.
//
// POURQUOI un theme central ?
// MUI applique automatiquement les couleurs/typographies definies ici a TOUS ses composants.
// Si on change la couleur primaire, tous les boutons, badges, AppBar... suivent.

import { createTheme } from '@mui/material/styles'

const theme = createTheme({
  // Palette : couleurs principales de l'app.
  palette: {
    mode: 'light',
    primary: {
      // Vert "terrain de foot" -> identite visuelle du projet.
      main: '#2e7d32',
    },
    secondary: {
      main: '#1976d2', // bleu pour boutons secondaires
    },
    background: {
      default: '#f4f6f8', // fond gris tres clair plus elegant que le blanc pur
    },
  },

  // Typographie : fonts par defaut.
  typography: {
    fontFamily: 'Roboto, "Helvetica Neue", Arial, sans-serif',
    h1: { fontSize: '2rem', fontWeight: 600 },
    h2: { fontSize: '1.5rem', fontWeight: 600 },
  },

  // Surcharge globale : on rend les boutons MUI sans les majuscules par defaut.
  // POURQUOI ? "JOUEURS" en majuscules c'est pas tres lisible.
  components: {
    MuiButton: {
      styleOverrides: {
        root: { textTransform: 'none' },
      },
    },
  },
})

export default theme
