// ScoreDialog : modal pour creer ou modifier le score d'un match termine.
// Si le match a deja un score, on est en mode "edit" et on peut le supprimer.

import { useState, useEffect } from 'react'
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  Grid,
  Alert,
  Box,
  Typography,
} from '@mui/material'
import DeleteIcon from '@mui/icons-material/Delete'

import {
  useCreateScore,
  useUpdateScore,
  useDeleteScore,
} from '../../hooks/useScores'

const EMPTY_FORM = { butsDomicile: '', butsVisiteur: '' }

export default function ScoreDialog({ open, match, onClose, onSuccess }) {
  // Le mode est deduit de match.score : null = create, present = edit.
  const isEdit = Boolean(match?.score)

  const [formData, setFormData] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})

  const createMutation = useCreateScore()
  const updateMutation = useUpdateScore()
  const deleteMutation = useDeleteScore()
  // On determine la mutation "active" pour les boutons + erreurs.
  const activeMutation = isEdit ? updateMutation : createMutation

  // Pre-remplissage a l'ouverture.
  useEffect(() => {
    if (!open) return
    if (match?.score) {
      setFormData({
        butsDomicile: String(match.score.butsDomicile ?? ''),
        butsVisiteur: String(match.score.butsVisiteur ?? ''),
      })
    } else {
      setFormData(EMPTY_FORM)
    }
    setErrors({})
    createMutation.reset()
    updateMutation.reset()
    deleteMutation.reset()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, match])

  const handleChange = (field) => (e) => {
    setFormData((prev) => ({ ...prev, [field]: e.target.value }))
    if (errors[field]) {
      setErrors((prev) => {
        const next = { ...prev }
        delete next[field]
        return next
      })
    }
  }

  const validate = () => {
    const e = {}
    const dom = Number(formData.butsDomicile)
    const vis = Number(formData.butsVisiteur)
    if (formData.butsDomicile === '' || Number.isNaN(dom)) {
      e.butsDomicile = 'Nombre de buts requis'
    } else if (dom < 0) {
      e.butsDomicile = 'Doit etre >= 0'
    }
    if (formData.butsVisiteur === '' || Number.isNaN(vis)) {
      e.butsVisiteur = 'Nombre de buts requis'
    } else if (vis < 0) {
      e.butsVisiteur = 'Doit etre >= 0'
    }
    return e
  }

  const handleSubmit = (e) => {
    e.preventDefault()
    const validationErrors = validate()
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors)
      return
    }

    const payload = {
      butsDomicile: Number(formData.butsDomicile),
      butsVisiteur: Number(formData.butsVisiteur),
      matchId: match.id,
    }

    if (isEdit) {
      updateMutation.mutate(
        { id: match.score.id, data: payload },
        { onSuccess: () => onSuccess('Score modifie.') }
      )
    } else {
      createMutation.mutate(payload, {
        onSuccess: () => onSuccess('Score enregistre.'),
      })
    }
  }

  const handleDeleteScore = () => {
    if (!match?.score) return
    deleteMutation.mutate(match.score.id, {
      onSuccess: () => onSuccess('Score supprime.'),
    })
  }

  // Erreur API : on prend la 1ere mutation en erreur (ordre : create/update puis delete).
  const apiError =
    (activeMutation.isError &&
      (activeMutation.error?.response?.data?.message ||
        activeMutation.error?.message)) ||
    (deleteMutation.isError &&
      (deleteMutation.error?.response?.data?.message ||
        deleteMutation.error?.message))

  // L'utilisateur ne peut interagir avec rien pendant qu'une mutation tourne.
  const anyPending =
    createMutation.isPending ||
    updateMutation.isPending ||
    deleteMutation.isPending

  return (
    <Dialog
      open={open}
      onClose={anyPending ? undefined : onClose}
      maxWidth="xs"
      fullWidth
    >
      <DialogTitle>
        {isEdit ? 'Modifier le score' : 'Saisir le score'}
      </DialogTitle>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <DialogContent>
          {match && (
            <Typography variant="body2" sx={{ mb: 2, color: 'text.secondary' }}>
              Match du <strong>{match.dateMatch}</strong> a {match.lieu}
            </Typography>
          )}

          {apiError && <Alert severity="error" sx={{ mb: 2 }}>{apiError}</Alert>}

          <Grid container spacing={2}>
            <Grid size={6}>
              <TextField
                label="Buts domicile"
                type="number"
                fullWidth
                required
                value={formData.butsDomicile}
                onChange={handleChange('butsDomicile')}
                error={Boolean(errors.butsDomicile)}
                helperText={errors.butsDomicile}
                inputProps={{ min: 0 }}
                disabled={anyPending}
              />
            </Grid>
            <Grid size={6}>
              <TextField
                label="Buts visiteur"
                type="number"
                fullWidth
                required
                value={formData.butsVisiteur}
                onChange={handleChange('butsVisiteur')}
                error={Boolean(errors.butsVisiteur)}
                helperText={errors.butsVisiteur}
                inputProps={{ min: 0 }}
                disabled={anyPending}
              />
            </Grid>
          </Grid>

          <Typography variant="caption" color="text.secondary" sx={{ display: 'block', mt: 2 }}>
            Le resultat (VICTOIRE/DEFAITE/NUL) sera calcule automatiquement par le backend.
          </Typography>
        </DialogContent>
        <DialogActions sx={{ justifyContent: 'space-between', px: 3 }}>
          {/* En mode edit, bouton "Supprimer score" a gauche.
              On utilise color=error pour signaler l'action destructive. */}
          <Box>
            {isEdit && (
              <Button
                color="error"
                startIcon={<DeleteIcon />}
                onClick={handleDeleteScore}
                disabled={anyPending}
              >
                Supprimer
              </Button>
            )}
          </Box>

          <Box>
            <Button onClick={onClose} disabled={anyPending} sx={{ mr: 1 }}>
              Annuler
            </Button>
            <Button type="submit" variant="contained" disabled={anyPending}>
              {anyPending
                ? 'Enregistrement...'
                : isEdit
                ? 'Modifier'
                : 'Enregistrer'}
            </Button>
          </Box>
        </DialogActions>
      </Box>
    </Dialog>
  )
}
