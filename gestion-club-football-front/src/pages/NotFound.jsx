// Page 404 : affichee pour toute URL non reconnue.
import { Box, Typography, Button } from '@mui/material'
import { useNavigate } from 'react-router-dom'

export default function NotFound() {
  const navigate = useNavigate()
  return (
    <Box sx={{ textAlign: 'center', mt: 10 }}>
      <Typography variant="h1">404</Typography>
      <Typography sx={{ mb: 3 }}>Cette page n'existe pas.</Typography>
      <Button variant="contained" onClick={() => navigate('/')}>
        Retour au Dashboard
      </Button>
    </Box>
  )
}
