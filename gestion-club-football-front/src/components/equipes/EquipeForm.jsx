// EquipeForm : modal formulaire create / edit pour les equipes.
// Memes patterns que JoueurForm (voir commentaires la-bas pour le detail).

import { useState, useEffect } from 'react'
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  MenuItem,
  Button,
  Grid,
  Alert,
  Box,
} from '@mui/material'

import { useCreateEquipe, useUpdateEquipe } from '../../hooks/useEquipes'

const CATEGORIES = ['JEUNES', 'SENIOR', 'RESERVE']

// L'annee max acceptee = annee courante. On la calcule dynamiquement cote front,
// meme si le backend a Max(2026) en dur (a corriger cote backend - voir TODO).
const CURRENT_YEAR = new Date().getFullYear()

const EMPTY_FORM = {
  nom: '',
  anneeCreation: '',
  categorie: '',
}

export default function EquipeForm({ open, mode, initialEquipe, onClose, onSuccess }) {
  const [formData, setFormData] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})

  const createMutation = useCreateEquipe()
  const updateMutation = useUpdateEquipe()
  const activeMutation = mode === 'edit' ? updateMutation : createMutation

  // Reset / pre-remplissage a l'ouverture.
  useEffect(() => {
    if (!open) return

    if (mode === 'edit' && initialEquipe) {
      setFormData({
        nom: initialEquipe.nom ?? '',
        anneeCreation: String(initialEquipe.anneeCreation ?? ''),
        categorie: initialEquipe.categorie ?? '',
      })
    } else {
      setFormData(EMPTY_FORM)
    }
    setErrors({})
    activeMutation.reset()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, mode, initialEquipe])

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
    if (!formData.nom.trim()) e.nom = 'Le nom est obligatoire'
    if (!formData.categorie) e.categorie = 'La categorie est obligatoire'

    const yearNum = Number(formData.anneeCreation)
    if (!formData.anneeCreation || Number.isNaN(yearNum)) {
      e.anneeCreation = 'L\'annee doit etre un nombre'
    } else if (yearNum < 1900 || yearNum > CURRENT_YEAR) {
      e.anneeCreation = `L'annee doit etre entre 1900 et ${CURRENT_YEAR}`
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
      nom: formData.nom.trim(),
      anneeCreation: Number(formData.anneeCreation),
      categorie: formData.categorie,
    }

    if (mode === 'edit') {
      updateMutation.mutate(
        { id: initialEquipe.id, data: payload },
        { onSuccess: () => onSuccess(`${payload.nom} a ete modifiee.`) }
      )
    } else {
      createMutation.mutate(payload, {
        onSuccess: () => onSuccess(`${payload.nom} a ete creee.`),
      })
    }
  }

  const apiError = activeMutation.isError
    ? activeMutation.error?.response?.data?.message || activeMutation.error?.message
    : null

  return (
    <Dialog
      open={open}
      onClose={activeMutation.isPending ? undefined : onClose}
      maxWidth="sm"
      fullWidth
    >
      <DialogTitle>
        {mode === 'edit' ? 'Modifier l\'equipe' : 'Nouvelle equipe'}
      </DialogTitle>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <DialogContent>
          {apiError && <Alert severity="error" sx={{ mb: 2 }}>{apiError}</Alert>}

          <Grid container spacing={2}>
            <Grid size={{ xs: 12 }}>
              <TextField
                label="Nom"
                fullWidth
                required
                value={formData.nom}
                onChange={handleChange('nom')}
                error={Boolean(errors.nom)}
                helperText={errors.nom}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Annee de creation"
                type="number"
                fullWidth
                required
                value={formData.anneeCreation}
                onChange={handleChange('anneeCreation')}
                error={Boolean(errors.anneeCreation)}
                helperText={errors.anneeCreation || `1900 - ${CURRENT_YEAR}`}
                inputProps={{ min: 1900, max: CURRENT_YEAR }}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Categorie"
                fullWidth
                required
                value={formData.categorie}
                onChange={handleChange('categorie')}
                error={Boolean(errors.categorie)}
                helperText={errors.categorie}
                disabled={activeMutation.isPending}
              >
                {CATEGORIES.map((c) => (
                  <MenuItem key={c} value={c}>{c}</MenuItem>
                ))}
              </TextField>
            </Grid>
          </Grid>
        </DialogContent>
        <DialogActions>
          <Button onClick={onClose} disabled={activeMutation.isPending}>
            Annuler
          </Button>
          <Button type="submit" variant="contained" disabled={activeMutation.isPending}>
            {activeMutation.isPending
              ? 'Enregistrement...'
              : mode === 'edit'
              ? 'Modifier'
              : 'Creer'}
          </Button>
        </DialogActions>
      </Box>
    </Dialog>
  )
}
