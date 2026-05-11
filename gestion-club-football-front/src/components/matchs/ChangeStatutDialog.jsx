// ChangeStatutDialog : mini-modal pour changer le statut d'un match.
// Une seule action -> on n'utilise pas le full MatchForm.

import { useState, useEffect } from 'react'
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem,
  Button,
  Alert,
  Box,
  Typography,
} from '@mui/material'

import { useChangeMatchStatut } from '../../hooks/useMatchs'

const STATUTS = ['PROGRAMME', 'EN_COURS', 'TERMINE']

export default function ChangeStatutDialog({ open, match, onClose, onSuccess }) {
  // Statut local : initialise avec le statut actuel pour le pre-selectionner.
  const [statut, setStatut] = useState('')
  const [error, setError] = useState('')

  const mutation = useChangeMatchStatut()

  // Pre-selection a l'ouverture.
  useEffect(() => {
    if (open && match) {
      setStatut(match.statut ?? '')
      setError('')
      mutation.reset()
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, match])

  const handleSubmit = (e) => {
    e.preventDefault()
    if (!statut) {
      setError('Selectionne un statut')
      return
    }
    if (statut === match.statut) {
      setError('Le statut est deja ' + statut)
      return
    }

    mutation.mutate(
      { id: match.id, statut },
      {
        onSuccess: () => {
          onSuccess(`Le statut du match a ete change en ${statut}.`)
        },
      }
    )
  }

  const apiError = mutation.isError
    ? mutation.error?.response?.data?.message || mutation.error?.message
    : null

  return (
    <Dialog
      open={open}
      onClose={mutation.isPending ? undefined : onClose}
      maxWidth="xs"
      fullWidth
    >
      <DialogTitle>Changer le statut</DialogTitle>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <DialogContent>
          {match && (
            <Typography variant="body2" sx={{ mb: 2, color: 'text.secondary' }}>
              Match du <strong>{match.dateMatch}</strong> a {match.lieu}.
              <br />
              Statut actuel : <strong>{match.statut}</strong>
            </Typography>
          )}

          {(error || apiError) && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error || apiError}
            </Alert>
          )}

          <TextField
            select
            label="Nouveau statut"
            fullWidth
            required
            value={statut}
            onChange={(e) => {
              setStatut(e.target.value)
              setError('')
            }}
            disabled={mutation.isPending}
          >
            {STATUTS.map((s) => (
              <MenuItem key={s} value={s}>{s}</MenuItem>
            ))}
          </TextField>
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose} disabled={mutation.isPending}>
            Annuler
          </Button>
          <Button type="submit" variant="contained" disabled={mutation.isPending}>
            {mutation.isPending ? 'Modification...' : 'Valider'}
          </Button>
        </DialogActions>
      </Box>
    </Dialog>
  )
}
