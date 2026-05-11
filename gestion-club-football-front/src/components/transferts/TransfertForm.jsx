// TransfertForm : modal create / edit transfert.
//
// Specificite : la "duree" n'a de sens que pour un PRET.
// Quand l'user choisit VENTE, on desactive et on remet a 0 la duree.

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
  InputAdornment,
} from '@mui/material'

import { useCreateTransfert, useUpdateTransfert } from '../../hooks/useTransferts'
import { useJoueurs } from '../../hooks/useJoueurs'

const TYPES = ['PRET', 'VENTE']

const EMPTY_FORM = {
  dateTransfert: '',
  montant: '',
  clubDestination: '',
  duree: '',
  type: '',
  joueurId: '',
}

export default function TransfertForm({
  open,
  mode,
  initialTransfert,
  onClose,
  onSuccess,
}) {
  const [formData, setFormData] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})

  const createMutation = useCreateTransfert()
  const updateMutation = useUpdateTransfert()
  const activeMutation = mode === 'edit' ? updateMutation : createMutation

  // Recuperation des joueurs pour le dropdown. size=1000 pour avoir tout le monde.
  const { data: joueursData, isLoading: joueursLoading } = useJoueurs({ size: 1000 })
  const joueurs = joueursData?.content ?? []

  // Pre-remplissage en mode edit.
  useEffect(() => {
    if (!open) return

    if (mode === 'edit' && initialTransfert) {
      setFormData({
        dateTransfert: initialTransfert.dateTransfert ?? '',
        montant: String(initialTransfert.montant ?? ''),
        clubDestination: initialTransfert.clubDestination ?? '',
        duree: String(initialTransfert.duree ?? ''),
        type: initialTransfert.type ?? '',
        joueurId: '', // resolu plus bas via match nom+prenom
      })
    } else {
      setFormData(EMPTY_FORM)
    }
    setErrors({})
    activeMutation.reset()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, mode, initialTransfert])

  // Resolution joueurId via nom+prenom apres chargement des joueurs.
  useEffect(() => {
    if (
      mode === 'edit' &&
      initialTransfert?.joueurNom &&
      initialTransfert?.joueurPrenom &&
      joueurs.length > 0
    ) {
      const match = joueurs.find(
        (j) =>
          j.nom === initialTransfert.joueurNom &&
          j.prenom === initialTransfert.joueurPrenom
      )
      if (match) {
        setFormData((prev) => ({ ...prev, joueurId: String(match.id) }))
      }
    }
  }, [mode, initialTransfert, joueurs])

  const handleChange = (field) => (e) => {
    const value = e.target.value
    setFormData((prev) => {
      // Si on bascule sur VENTE, on remet duree a 0 (pas pertinent).
      if (field === 'type' && value === 'VENTE') {
        return { ...prev, type: value, duree: '0' }
      }
      return { ...prev, [field]: value }
    })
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
    if (!formData.dateTransfert) e.dateTransfert = 'La date est obligatoire'
    if (!formData.clubDestination.trim()) e.clubDestination = 'Le club est obligatoire'
    if (!formData.type) e.type = 'Le type est obligatoire'
    if (!formData.joueurId) e.joueurId = 'Le joueur est obligatoire'

    const montantNum = Number(formData.montant)
    if (formData.montant === '' || Number.isNaN(montantNum)) {
      e.montant = 'Le montant doit etre un nombre'
    } else if (montantNum < 0) {
      e.montant = 'Le montant ne peut pas etre negatif'
    }

    const dureeNum = Number(formData.duree)
    if (formData.duree === '' || Number.isNaN(dureeNum)) {
      e.duree = 'La duree doit etre un nombre'
    } else if (dureeNum < 0) {
      e.duree = 'La duree ne peut pas etre negative'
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
      dateTransfert: formData.dateTransfert,
      montant: Number(formData.montant),
      clubDestination: formData.clubDestination.trim(),
      duree: Number(formData.duree),
      type: formData.type,
      joueurId: Number(formData.joueurId),
    }

    if (mode === 'edit') {
      updateMutation.mutate(
        { id: initialTransfert.id, data: payload },
        { onSuccess: () => onSuccess('Transfert modifie.') }
      )
    } else {
      createMutation.mutate(payload, {
        onSuccess: () => onSuccess('Transfert cree.'),
      })
    }
  }

  const apiError = activeMutation.isError
    ? activeMutation.error?.response?.data?.message || activeMutation.error?.message
    : null

  // Pour desactiver le champ Duree quand type = VENTE.
  const isVente = formData.type === 'VENTE'

  return (
    <Dialog
      open={open}
      onClose={activeMutation.isPending ? undefined : onClose}
      maxWidth="sm"
      fullWidth
    >
      <DialogTitle>
        {mode === 'edit' ? 'Modifier le transfert' : 'Nouveau transfert'}
      </DialogTitle>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <DialogContent>
          {apiError && <Alert severity="error" sx={{ mb: 2 }}>{apiError}</Alert>}

          <Grid container spacing={2}>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Date"
                type="date"
                fullWidth
                required
                value={formData.dateTransfert}
                onChange={handleChange('dateTransfert')}
                error={Boolean(errors.dateTransfert)}
                helperText={errors.dateTransfert}
                // shrink:true sur l'inputLabel = label reste en haut meme si champ vide.
                // Utile pour les <input type="date"> dont la valeur affiche un placeholder.
                slotProps={{ inputLabel: { shrink: true } }}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Type"
                fullWidth
                required
                value={formData.type}
                onChange={handleChange('type')}
                error={Boolean(errors.type)}
                helperText={errors.type}
                disabled={activeMutation.isPending}
              >
                {TYPES.map((t) => (
                  <MenuItem key={t} value={t}>{t}</MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12 }}>
              <TextField
                select
                label="Joueur"
                fullWidth
                required
                value={formData.joueurId}
                onChange={handleChange('joueurId')}
                error={Boolean(errors.joueurId)}
                helperText={errors.joueurId || (joueursLoading ? 'Chargement...' : '')}
                disabled={activeMutation.isPending || joueursLoading}
              >
                {joueurs.length === 0 ? (
                  <MenuItem value="" disabled>Aucun joueur disponible</MenuItem>
                ) : (
                  joueurs.map((j) => (
                    <MenuItem key={j.id} value={String(j.id)}>
                      {j.prenom} {j.nom} (#{j.numero})
                    </MenuItem>
                  ))
                )}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12 }}>
              <TextField
                label="Club destination"
                fullWidth
                required
                value={formData.clubDestination}
                onChange={handleChange('clubDestination')}
                error={Boolean(errors.clubDestination)}
                helperText={errors.clubDestination}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Montant"
                type="number"
                fullWidth
                required
                value={formData.montant}
                onChange={handleChange('montant')}
                error={Boolean(errors.montant)}
                helperText={errors.montant}
                // EndAdornment : symbole "€" a la fin du champ.
                // Note : "input.htmlInput" remplace l'ancien "inputProps" minuscule (HTML brut).
                slotProps={{
                  input: {
                    endAdornment: <InputAdornment position="end">€</InputAdornment>,
                  },
                  htmlInput: { min: 0, step: 1000 },
                }}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Duree"
                type="number"
                fullWidth
                required
                value={formData.duree}
                onChange={handleChange('duree')}
                error={Boolean(errors.duree)}
                // helperText explique le comportement quand VENTE.
                helperText={
                  errors.duree ||
                  (isVente
                    ? 'Non applicable pour une vente'
                    : 'En mois')
                }
                slotProps={{
                  input: {
                    endAdornment: <InputAdornment position="end">mois</InputAdornment>,
                  },
                  htmlInput: { min: 0 },
                }}
                disabled={activeMutation.isPending || isVente}
              />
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
