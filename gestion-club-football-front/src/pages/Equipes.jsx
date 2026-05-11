// Page Equipes : liste + filtre categorie + CRUD complet.
// Filtrage cote client (la liste est petite).

import { useState, useMemo } from 'react'
import {
  Box,
  Typography,
  Paper,
  TextField,
  MenuItem,
  Button,
  Stack,
  Snackbar,
  Alert,
} from '@mui/material'
import AddIcon from '@mui/icons-material/Add'
import ClearIcon from '@mui/icons-material/Clear'

import { useEquipes, useDeleteEquipe } from '../hooks/useEquipes'
import EquipeList from '../components/equipes/EquipeList'
import EquipeForm from '../components/equipes/EquipeForm'
import RequireAdmin from '../components/common/RequireAdmin'
import ConfirmDialog from '../components/common/ConfirmDialog'

const CATEGORIES = ['JEUNES', 'SENIOR', 'RESERVE']

export default function Equipes() {
  // Filtre cote client.
  const [filterCategorie, setFilterCategorie] = useState('')

  // Modaux.
  const [equipeToDelete, setEquipeToDelete] = useState(null)
  const [formState, setFormState] = useState(null)
  const [snackbar, setSnackbar] = useState(null)

  // Data + mutations.
  const { data: allEquipes = [], isLoading, isError } = useEquipes()
  const deleteMutation = useDeleteEquipe()

  // Filtrage cote client.
  // useMemo : evite de refiltrer a chaque render quand rien n'a change.
  // POURQUOI utile ici ? La liste peut avoir 50+ equipes, le filter est leger mais on le fait propre.
  const equipes = useMemo(() => {
    if (!filterCategorie) return allEquipes
    return allEquipes.filter((eq) => eq.categorie === filterCategorie)
  }, [allEquipes, filterCategorie])

  // === Handlers ===
  const handleEdit = (equipe) => setFormState({ mode: 'edit', equipe })
  const handleCreate = () => setFormState({ mode: 'create' })
  const handleCloseForm = () => setFormState(null)
  const handleFormSuccess = (message) => {
    setFormState(null)
    setSnackbar({ severity: 'success', message })
  }

  const handleDelete = (equipe) => setEquipeToDelete(equipe)
  const handleConfirmDelete = () => {
    if (!equipeToDelete) return
    deleteMutation.mutate(equipeToDelete.id, {
      onSuccess: () => {
        setSnackbar({
          severity: 'success',
          message: `${equipeToDelete.nom} a ete supprimee.`,
        })
        setEquipeToDelete(null)
      },
    })
  }

  return (
    <>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h1">Equipes</Typography>
        <RequireAdmin>
          <Button variant="contained" startIcon={<AddIcon />} onClick={handleCreate}>
            Nouvelle equipe
          </Button>
        </RequireAdmin>
      </Box>

      {/* Filtre */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            select
            label="Categorie"
            size="small"
            value={filterCategorie}
            onChange={(e) => setFilterCategorie(e.target.value)}
            sx={{ minWidth: 200 }}
          >
            <MenuItem value="">Toutes</MenuItem>
            {CATEGORIES.map((c) => (
              <MenuItem key={c} value={c}>{c}</MenuItem>
            ))}
          </TextField>

          <Button
            variant="outlined"
            startIcon={<ClearIcon />}
            onClick={() => setFilterCategorie('')}
          >
            Reinitialiser
          </Button>
        </Stack>
      </Paper>

      <EquipeList
        equipes={equipes}
        isLoading={isLoading}
        isError={isError}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      <EquipeForm
        open={Boolean(formState)}
        mode={formState?.mode}
        initialEquipe={formState?.equipe}
        onClose={handleCloseForm}
        onSuccess={handleFormSuccess}
      />

      <ConfirmDialog
        open={Boolean(equipeToDelete)}
        title="Supprimer l'equipe ?"
        message={
          equipeToDelete
            ? `Confirmer la suppression de "${equipeToDelete.nom}" ? Cette action est irreversible. Les joueurs et entraineurs lies a cette equipe pourraient etre affectes.`
            : ''
        }
        confirmText="Supprimer"
        loading={deleteMutation.isPending}
        errorMessage={
          deleteMutation.isError
            ? deleteMutation.error?.response?.data?.message || deleteMutation.error?.message
            : null
        }
        onConfirm={handleConfirmDelete}
        onCancel={() => {
          setEquipeToDelete(null)
          deleteMutation.reset()
        }}
      />

      <Snackbar
        open={Boolean(snackbar)}
        autoHideDuration={3000}
        onClose={() => setSnackbar(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
      >
        {snackbar ? (
          <Alert
            onClose={() => setSnackbar(null)}
            severity={snackbar.severity}
            variant="filled"
            sx={{ width: '100%' }}
          >
            {snackbar.message}
          </Alert>
        ) : undefined}
      </Snackbar>
    </>
  )
}
