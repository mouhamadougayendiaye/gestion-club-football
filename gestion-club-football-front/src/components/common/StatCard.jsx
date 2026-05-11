// StatCard : carte affichant une statistique (nombre + label + icone).
// Utilise sur le Dashboard pour les compteurs.

import { Card, CardContent, Typography, Box } from '@mui/material'

export default function StatCard({ label, value, icon, color = 'primary.main' }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        {/* display:flex pour aligner l'icone a gauche et le texte a droite. */}
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
          {/* Cercle colore qui contient l'icone. */}
          <Box
            sx={{
              width: 56,
              height: 56,
              borderRadius: '50%',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              bgcolor: color,
              color: 'white',
            }}
          >
            {icon}
          </Box>

          <Box>
            <Typography variant="body2" color="text.secondary">
              {label}
            </Typography>
            {/* Le compteur en gros. component="div" -> evite le warning si on met un nombre. */}
            <Typography variant="h2" component="div">
              {value}
            </Typography>
          </Box>
        </Box>
      </CardContent>
    </Card>
  )
}
