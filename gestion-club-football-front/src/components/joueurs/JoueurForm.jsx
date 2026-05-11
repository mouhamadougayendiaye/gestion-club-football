// JoueurForm : modal contenant le formulaire de creation OU modification d'un joueur.
//
// Une seule prop "mode" determine le comportement.
// Si mode === 'edit', "initialJoueur" doit etre fourni pour pre-remplir.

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

import { useCreateJoueur, useUpdateJoueur } from '../../hooks/useJoueurs'
import { useEquipes } from '../../hooks/useEquipes'
  
// Enums - on duplique ici car ils sont specifiques au formulaire.
const POSTES = ['GARDIEN', 'DEFENSEUR', 'MILIEU', 'ATTAQUANT']
const SITUATIONS = ['ACTIF', 'BLESSE', 'SUSPENDU', 'PRET', 'TRANSFERE']

// Etat initial du formulaire vide. On le declare en constante hors du composant
// pour pouvoir le reutiliser au reset (et eviter de recreer l'objet a chaque render).
const EMPTY_FORM = {
  nom: '',
  prenom: '',
  nationalite: '',
  age: '',          // string -> facilite la saisie ; on convertira en number a l'envoi
  numero: '',
  poste: '',
  situation: '',
  equipeId: '',
}

export default function JoueurForm({
  open,           // boolean : modal ouverte ?
  mode,           // 'create' ou 'edit'
  initialJoueur,  // object | null : joueur a pre-remplir (mode 'edit')
  onClose,        // callback : fermer la modal (annulation)
  onSuccess,      // callback : appele apres mutation reussie (avec un message)
}) {
  // === Etat du formulaire (un seul objet pour tous les champs) ===
  const [formData, setFormData] = useState(EMPTY_FORM)

  // === Etat de validation ===
  // errors = { nom: 'Le nom est obligatoire', age: '...' }
  // Champ absent du dict = pas d'erreur sur ce champ.
  const [errors, setErrors] = useState({})

  // === Mutations ===
  const createMutation = useCreateJoueur()
  const updateMutation = useUpdateJoueur()

  // Selon le mode, on bascule sur la bonne mutation.
  const activeMutation = mode === 'edit' ? updateMutation : createMutation

  // === Recuperation des equipes pour le dropdown ===
  const { data: equipes = [], isLoading: equipesLoading } = useEquipes()

  // === Pre-remplissage en mode edit + reset en mode create ===
  // useEffect qui depend de [open, mode, initialJoueur] : se relance quand on rouvre la modal.
  useEffect(() => {
    if (!open) return // pas besoin de reset quand la modal est fermee

    if (mode === 'edit' && initialJoueur) {
      // On ne copie QUE les champs du formulaire (pas l'id, pas l'equipeNom...).
      // On convertit l'age en string pour matcher le type de l'input number.
      setFormData({
        nom: initialJoueur.nom ?? '',
        prenom: initialJoueur.prenom ?? '',
        nationalite: initialJoueur.nationalite ?? '',
        age: String(initialJoueur.age ?? ''),
        numero: initialJoueur.numero ?? '',
        poste: initialJoueur.poste ?? '',
        situation: initialJoueur.situation ?? '',
        // equipeId n'est pas dans la response DTO -> on le retrouve via equipeNom.
        // Ce mapping est imparfait (cf README/issue) ; on ameliorera plus tard.
        // Pour l'instant : on cherche par nom dans la liste des equipes.
        equipeId: '',
      })
    } else {
      setFormData(EMPTY_FORM)
    }
    setErrors({})
    activeMutation.reset() // efface l'eventuelle erreur d'une tentative precedente
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, mode, initialJoueur])

  // En mode edit, une fois les equipes chargees, on retrouve l'equipeId a partir de equipeNom.
  // POURQUOI un effet separe ? equipes est asynchrone, peut arriver apres l'effet ci-dessus.
  useEffect(() => {
    if (mode === 'edit' && initialJoueur?.equipeNom && equipes.length > 0) {
      const match = equipes.find((e) => e.nom === initialJoueur.equipeNom)
      if (match) {
        setFormData((prev) => ({ ...prev, equipeId: String(match.id) }))
      }
    }
  }, [mode, initialJoueur, equipes])

  // === Helper : changement de champ ===
  // factory : retourne un onChange dedie. handleChange('nom') = onChange du champ nom.
  const handleChange = (field) => (e) => {
    setFormData((prev) => ({ ...prev, [field]: e.target.value }))
    // On efface l'erreur du champ a la frappe -> meilleur UX qu'attendre la prochaine soumission.
    if (errors[field]) {
      setErrors((prev) => {
        const next = { ...prev }
        delete next[field]
        return next
      })
    }
  }

  // === Validation cote client (reproduit les contraintes Bean Validation) ===
  const validate = () => {
    const e = {}
    if (!formData.nom.trim()) e.nom = 'Le nom est obligatoire'
    if (!formData.prenom.trim()) e.prenom = 'Le prenom est obligatoire'
    if (!formData.nationalite.trim()) e.nationalite = 'La nationalite est obligatoire'
    if (!formData.numero.trim()) e.numero = 'Le numero est obligatoire'
    if (!formData.poste) e.poste = 'Le poste est obligatoire'
    if (!formData.situation) e.situation = 'La situation est obligatoire'
    if (!formData.equipeId) e.equipeId = 'L\'equipe est obligatoire'

    // age : doit etre un nombre entre 15 et 45.
    const ageNum = Number(formData.age)
    if (!formData.age || Number.isNaN(ageNum)) {
      e.age = 'L\'age doit etre un nombre'
    } else if (ageNum < 15 || ageNum > 45) {
      e.age = 'L\'age doit etre entre 15 et 45'
    }

    return e
  }

  // === Soumission ===
  // e.preventDefault() : evite que le navigateur recharge la page (comportement par defaut d'un form).
  const handleSubmit = (e) => {
    e.preventDefault()

    const validationErrors = validate()
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors)
      return
    }

    // Construction du DTO pour l'API. age et equipeId doivent etre des nombres.
    const payload = {
      nom: formData.nom.trim(),
      prenom: formData.prenom.trim(),
      nationalite: formData.nationalite.trim(),
      age: Number(formData.age),
      numero: formData.numero.trim(),
      poste: formData.poste,
      situation: formData.situation,
      equipeId: Number(formData.equipeId),
    }

    if (mode === 'edit') {
      updateMutation.mutate(
        { id: initialJoueur.id, data: payload },
        {
          onSuccess: () => {
            onSuccess(`${payload.prenom} ${payload.nom} a ete modifie.`)
          },
        }
      )
    } else {
      createMutation.mutate(payload, {
        onSuccess: () => {
          onSuccess(`${payload.prenom} ${payload.nom} a ete cree.`)
        },
      })
    }
  }

  // Message d'erreur de l'API (apres mutation echouee).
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
      {/* component="form" + onSubmit : le bouton type="submit" declenche handleSubmit.
          Bonus : touche Enter dans un champ soumet le form -> meilleur UX clavier. */}
      <DialogTitle>
        {mode === 'edit' ? 'Modifier le joueur' : 'Nouveau joueur'}
      </DialogTitle>
      <Box component="form" onSubmit={handleSubmit} noValidate>
        <DialogContent>
          {/* Erreur API en haut, en rouge */}
          {apiError && <Alert severity="error" sx={{ mb: 2 }}>{apiError}</Alert>}

          <Grid container spacing={2}>
            <Grid size={{ xs: 12, sm: 6 }}>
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
                label="Prenom"
                fullWidth
                required
                value={formData.prenom}
                onChange={handleChange('prenom')}
                error={Boolean(errors.prenom)}
                helperText={errors.prenom}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                label="Nationalite"
                fullWidth
                required
                value={formData.nationalite}
                onChange={handleChange('nationalite')}
                error={Boolean(errors.nationalite)}
                helperText={errors.nationalite}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 6, sm: 3 }}>
              <TextField
                label="Age"
                type="number"
                fullWidth
                required
                value={formData.age}
                onChange={handleChange('age')}
                error={Boolean(errors.age)}
                helperText={errors.age || '15 - 45'}
                inputProps={{ min: 15, max: 45 }}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 6, sm: 3 }}>
              <TextField
                label="Numero"
                fullWidth
                required
                value={formData.numero}
                onChange={handleChange('numero')}
                error={Boolean(errors.numero)}
                helperText={errors.numero}
                disabled={activeMutation.isPending}
              />
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Poste"
                fullWidth
                required
                value={formData.poste}
                onChange={handleChange('poste')}
                error={Boolean(errors.poste)}
                helperText={errors.poste}
                disabled={activeMutation.isPending}
              >
                {POSTES.map((p) => (
                  <MenuItem key={p} value={p}>{p}</MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12, sm: 6 }}>
              <TextField
                select
                label="Situation"
                fullWidth
                required
                value={formData.situation}
                onChange={handleChange('situation')}
                error={Boolean(errors.situation)}
                helperText={errors.situation}
                disabled={activeMutation.isPending}
              >
                {SITUATIONS.map((s) => (
                  <MenuItem key={s} value={s}>{s}</MenuItem>
                ))}
              </TextField>
            </Grid>
            <Grid size={{ xs: 12 }}>
              <TextField
                select
                label="Equipe"
                fullWidth
                required
                value={formData.equipeId}
                onChange={handleChange('equipeId')}
                error={Boolean(errors.equipeId)}
                helperText={errors.equipeId || (equipesLoading ? 'Chargement des equipes...' : '')}
                disabled={activeMutation.isPending || equipesLoading}
              >
                {equipes.length === 0 ? (
                  <MenuItem value="" disabled>Aucune equipe disponible</MenuItem>
                ) : (
                  equipes.map((eq) => (
                    <MenuItem key={eq.id} value={String(eq.id)}>
                      {eq.nom}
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
          <Button
            type="submit"
            variant="contained"
            disabled={activeMutation.isPending}
          >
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
