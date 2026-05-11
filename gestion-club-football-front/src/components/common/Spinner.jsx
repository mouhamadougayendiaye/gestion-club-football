// Spinner : indicateur de chargement reutilisable.
// Centre + padding pour qu'il soit lisible dans n'importe quel container.

import { Box, CircularProgress, Typography } from '@mui/material'

export default function Spinner({ message, size = 40 }) {
  return (
    <Box
      sx={{
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        py: 6, // padding vertical 48px
        gap: 2,
      }}
    >
      <CircularProgress size={size} />
      {/* Message optionnel sous le spinner. */}
      {message && (
        <Typography variant="body2" color="text.secondary">
          {message}
        </Typography>
      )}
    </Box>
  )
}
