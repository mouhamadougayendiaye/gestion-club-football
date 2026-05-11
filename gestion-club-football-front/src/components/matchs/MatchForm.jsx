// MatchForm : modal formulaire create / edit pour les matchs.
//
// Champs :
//   - dateMatch (date)
//   - lieu (texte)
//   - statut (enum)
//   - entraineurId (dropdown - hook useEntraineurs)
//   - typeMatch (enum)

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

import { useCreateMatch, useUpdateMatch } from '../../hooks/useMatchs'
import { useEntraineurs } from '../../hooks/useEntraineurs'

const STATUTS = ['PROGRAMME', 'EN_COURS', 'TERMINE']
const TYPES = ['AMICAL', 'CHAMPIONNAT', 'COUPE']

const EMPTY_FORM = {
  dateMatch: '',
  lieu: '',
  statut: '',
  entraineurId: '',
  typeMatch: '',
}

export default function MatchForm({ open, mode, initialMatch, onClose, onSuccess }) {
  const [formData, setFormData] = useState(EMPTY_FORM)
  const [errors, setErrors] = useState({})

  const createMutation = useCreateMatch()
  const updateMutation = useUpdateMatch()
  const activeMutation = mode === 'edit' ? updateMutation : createMutation

  const { data: entraineurs = [], isLoading: entraineursLoading } = useEntraineurs()

  // Pre-remplissage en mode edit.
  useEffect(() => {
    if (!open) return

    if (mode === 'edit' && initialMatch) {
      setFormData({
        dateMatch: initialMatch.dateMatch ?? '',
        lieu: initialMatch.lieu ?? '',
        statut: initialMatch.statut ?? '',
        // Le DTO ne fournit pas entraineurId -> on retrouvera via match nom+prenom plus bas.
        entraineurId: '',
        // Le DTO ne fournit pas typeMatch a ce stade dans MatchResponseDTO -> a verifier en debug.
        // Temporairement chaine vide ; l'utilisateur devra le re-selectionner.
        typeMatch: initialMatch.typeMatch ?? '',
      })
    } else {
      setFormData(EMPTY_FORM)
    }
    setErrors({})
    activeMutation.reset()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, mode, initialMatch])

  // Match d'entraineur par nom+prenom apres chargement.
  // Quand entraineurId sera dans le DTO (cf TODO backend), on simplifiera.
  useEffect(() => {
    if (
      mode === 'edit' &&
      initialMatch?.entraineurNom &&
      initialMatch?.entraineurPrenom &&
      entraineurs.length > 0
    ) {
      const match = entraineurs.find(
        (e) =>
          e.nom === initialMatch.entraineurNom &&
          e.prenom === initialMatch.entraineurPrenom
      )
      if (match) {
        setFormData((prev) => ({ ...prev, entraineurId: String(match.id) }))
      }
    }
  }, [mode, initialMatch, entraineurs])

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
    if (!formData.dateMatch) e.dateMatch = 'La date est obligatoire'
    if (!formData.lieu.trim()) e.lieu = 'Le lieu est obligatoire'
    if (!formData.statut) e.statut = 'Le statut est obligatoire'
    if (!formData.entraineurId) e.entraineurId = 'L\'entraineur est obligatoire'
    if (!formData.typeMatch) e.typeMatch = 'Le type de match est obligatoire'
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
      dateMatch: formData.dateMatch, // YYYY-MM-DD attendu par LocalDate cote Spring
      lieu: formData.lieu.trim(),
      statut: formData.statut,
      entraineurId: Number(formData.entraineurId),
      typeMatch: formData.typeMatch,
    }

    if (mode === 'edit') {
      updateMutation.mutate(
        { id: initialMatch.id, data: payload },
        {
          onSuccess: () =>
            onSuccess(`Le match du ${payload.dateMatch} a ete modifie.`),
        }
      )
    } else {
      createMutation.mutate(payload, {
        onSuccess: () =>
          onSuccess(`Le match du ${payload.dateMatch} a ete cree.`),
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
        {mode === 'edit' ? 'Modifier le match' : 'Nouveau match'}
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
                value={formData.dateMatch}
                onChange={handleChange('dateMatch')}
                error={Boolean(errors.dateMatch)}
                helperText={errors.dateMatch}
                // shrink:true : force le label a rester en haut meme avec un input vide.
                // POURQUOI : sinon le label se superpose au placeholder "jj/mm/aaaa".
                slotProps={{ inputLabel: { shrink: true } }}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Lieu"
                fullWidth
                required
                value={formData.lieu}
                onChange={handleChange('lieu')}
                error={Boolean(errors.lieu)}
                helperText={errors.lieu}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Statut"
                fullWidth
                required
                value={formData.statut}
                onChange={handleChange('statut')}
                error={Boolean(errors.statut)}
                helperText={errors.statut}
                disabled={activeMutation.isPending}
              >
                {STATUTS.map((s) => (
                  <MenuItem key={s} value={s}>{s}</MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Type de match"
                fullWidth
                required
                value={formData.typeMatch}
                onChange={handleChange('typeMatch')}
                error={Boolean(errors.typeMatch)}
                helperText={errors.typeMatch}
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
                label="Entraineur"
                fullWidth
                required
                value={formData.entraineurId}
                onChange={handleChange('entraineurId')}
                error={Boolean(errors.entraineurId)}
                helperText={errors.entraineurId || (entraineursLoading ? 'Chargement...' : '')}
                disabled={activeMutation.isPending || entraineursLoading}
              >
                {entraineurs.length === 0 ? (
                  <MenuItem value="" disabled>Aucun entraineur disponible</MenuItem>
                ) : (
                  entraineurs.map((ent) => (
                    <MenuItem key={ent.id} value={String(ent.id)}>
                      {ent.prenom} {ent.nom}
                    </MenuItem>
                  ))
                )}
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
