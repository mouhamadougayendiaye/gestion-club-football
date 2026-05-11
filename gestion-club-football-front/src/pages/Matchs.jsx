// Page Matchs : liste paginee + filtres + CRUD.
// Pas encore : changement de statut (9.2.2) ni gestion du score (9.2.3).

import { useState } from 'react'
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

import { useMatchsSearch, useDeleteMatch } from '../hooks/useMatchs'
import MatchList from '../components/matchs/MatchList'
import MatchForm from '../components/matchs/MatchForm'
import ChangeStatutDialog from '../components/matchs/ChangeStatutDialog'
import ScoreDialog from '../components/matchs/ScoreDialog'
import RequireAdmin from '../components/common/RequireAdmin'
import ConfirmDialog from '../components/common/ConfirmDialog'

const STATUTS = ['PROGRAMME', 'EN_COURS', 'TERMINE']
const TYPES = ['AMICAL', 'CHAMPIONNAT', 'COUPE']

export default function Matchs() {
  // === Filtres + pagination ===
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [filterStatut, setFilterStatut] = useState('')
  const [filterType, setFilterType] = useState('')
  const [filterLieu, setFilterLieu] = useState('')

  // === Modaux ===
  const [matchToDelete, setMatchToDelete] = useState(null)
  const [formState, setFormState] = useState(null)
  // matchToChangeStatut : null = modal fermee, sinon = match cible
  const [matchToChangeStatut, setMatchToChangeStatut] = useState(null)
  // matchForScore : null = modal score fermee, sinon = match cible
  const [matchForScore, setMatchForScore] = useState(null)
  const [snackbar, setSnackbar] = useState(null)

  // === Data ===
  const { data, isLoading, isError } = useMatchsSearch({
    statut: filterStatut || undefined,
    typeMatch: filterType || undefined,
    lieu: filterLieu || undefined,
    page,
    size: rowsPerPage,
  })

  const matchs = data?.content ?? []
  const totalElements = data?.totalElements ?? 0

  // Mutation suppression.
  const deleteMutation = useDeleteMatch()

  // === Handlers ===
  const handleFilterChange = (setter) => (value) => {
    setter(value)
    setPage(0) // reset page a chaque filtre
  }

  const handleReset = () => {
    setFilterStatut('')
    setFilterType('')
    setFilterLieu('')
    setPage(0)
  }

  const handleEdit = (match) => setFormState({ mode: 'edit', match })
  const handleCreate = () => setFormState({ mode: 'create' })
  const handleCloseForm = () => setFormState(null)
  const handleFormSuccess = (message) => {
    setFormState(null)
    setSnackbar({ severity: 'success', message })
  }

  const handleDelete = (match) => setMatchToDelete(match)
  const handleChangeStatut = (match) => setMatchToChangeStatut(match)
  const handleStatutSuccess = (message) => {
    setMatchToChangeStatut(null)
    setSnackbar({ severity: 'success', message })
  }
  const handleEditScore = (match) => setMatchForScore(match)
  const handleScoreSuccess = (message) => {
    setMatchForScore(null)
    setSnackbar({ severity: 'success', message })
  }
  const handleConfirmDelete = () => {
    if (!matchToDelete) return
    deleteMutation.mutate(matchToDelete.id, {
      onSuccess: () => {
        setSnackbar({
          severity: 'success',
          message: `Le match du ${matchToDelete.dateMatch} a ete supprime.`,
        })
        setMatchToDelete(null)
      },
    })
  }

  return (
    <>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h1">Matchs</Typography>
        <RequireAdmin>
          <Button variant="contained" startIcon={<AddIcon />} onClick={handleCreate}>
            Nouveau match
          </Button>
        </RequireAdmin>
      </Box>

      {/* Filtres */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            select
            label="Statut"
            size="small"
            value={filterStatut}
            onChange={(e) => handleFilterChange(setFilterStatut)(e.target.value)}
            sx={{ minWidth: 160 }}
          >
            <MenuItem value="">Tous</MenuItem>
            {STATUTS.map((s) => (
              <MenuItem key={s} value={s}>{s}</MenuItem>
            ))}
          </TextField>

          <TextField
            select
            label="Type"
            size="small"
            value={filterType}
            onChange={(e) => handleFilterChange(setFilterType)(e.target.value)}
            sx={{ minWidth: 160 }}
          >
            <MenuItem value="">Tous</MenuItem>
            {TYPES.map((t) => (
              <MenuItem key={t} value={t}>{t}</MenuItem>
            ))}
          </TextField>
                           
          <TextField
            label="Lieu"
            size="small"
            value={filterLieu}
            onChange={(e) => handleFilterChange(setFilterLieu)(e.target.value)}
            sx={{ minWidth: 200 }}
          />
          
          <Button variant="outlined" startIcon={<ClearIcon />} onClick={handleReset}>
            Reinitialiser
          </Button>
        </Stack>                                
      </Paper>
       
      <MatchList
        matchs={matchs}
        totalElements={totalElements}
        page={page}
        rowsPerPage={rowsPerPage}
        isLoading={isLoading}
        isError={isError}
        onPageChange={setPage}
        onRowsPerPageChange={(newSize) => {
          setRowsPerPage(newSize)
          setPage(0)
        }}
        onEdit={handleEdit}
        onDelete={handleDelete}
        onChangeStatut={handleChangeStatut}
        onEditScore={handleEditScore}
      />

      <MatchForm
        open={Boolean(formState)}
        mode={formState?.mode}
        initialMatch={formState?.match}
        onClose={handleCloseForm}
        onSuccess={handleFormSuccess}
      />
  
      <ChangeStatutDialog
        open={Boolean(matchToChangeStatut)}
        match={matchToChangeStatut}
        onClose={() => setMatchToChangeStatut(null)}
        onSuccess={handleStatutSuccess}
      />

      <ScoreDialog
        open={Boolean(matchForScore)}
        match={matchForScore}
        onClose={() => setMatchForScore(null)}
        onSuccess={handleScoreSuccess}
      />

      <ConfirmDialog
        open={Boolean(matchToDelete)}
        title="Supprimer le match ?"
        message={
          matchToDelete
            ? `Confirmer la suppression du match du ${matchToDelete.dateMatch} (${matchToDelete.lieu}) ? Cette action est irreversible.`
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
          setMatchToDelete(null)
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
