// Page Transferts : liste paginee + filtres + CRUD.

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

import { useTransfertsSearch, useDeleteTransfert } from '../hooks/useTransferts'
import TransfertList from '../components/transferts/TransfertList'
import TransfertForm from '../components/transferts/TransfertForm'
import RequireAdmin from '../components/common/RequireAdmin'
import ConfirmDialog from '../components/common/ConfirmDialog'

const TYPES = ['PRET', 'VENTE']

export default function Transferts() {
  // Pagination + filtres.
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [filterType, setFilterType] = useState('')
  const [filterClub, setFilterClub] = useState('')
  const [filterDateDebut, setFilterDateDebut] = useState('')
  const [filterDateFin, setFilterDateFin] = useState('')

  // Modaux.
  const [transfertToDelete, setTransfertToDelete] = useState(null)
  const [formState, setFormState] = useState(null)
  const [snackbar, setSnackbar] = useState(null)

  // Data + mutations.
  const { data, isLoading, isError } = useTransfertsSearch({
    type: filterType || undefined,
    clubDestination: filterClub || undefined,
    dateDebut: filterDateDebut || undefined,
    dateFin: filterDateFin || undefined,
    page,
    size: rowsPerPage,
  })
  const transferts = data?.content ?? []
  const totalElements = data?.totalElements ?? 0

  const deleteMutation = useDeleteTransfert()

  // Handlers.
  const handleFilterChange = (setter) => (value) => {
    setter(value)
    setPage(0)
  }

  const handleReset = () => {
    setFilterType('')
    setFilterClub('')
    setFilterDateDebut('')
    setFilterDateFin('')
    setPage(0)
  }

  const handleEdit = (transfert) => setFormState({ mode: 'edit', transfert })
  const handleCreate = () => setFormState({ mode: 'create' })
  const handleCloseForm = () => setFormState(null)
  const handleFormSuccess = (message) => {
    setFormState(null)
    setSnackbar({ severity: 'success', message })
  }

  const handleDelete = (transfert) => setTransfertToDelete(transfert)
  const handleConfirmDelete = () => {
    if (!transfertToDelete) return
    deleteMutation.mutate(transfertToDelete.id, {
      onSuccess: () => {
        setSnackbar({
          severity: 'success',
          message: 'Transfert supprime.',
        })
        setTransfertToDelete(null)
      },
    })
  }

  return (
    <>
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h1">Transferts</Typography>
        <RequireAdmin>
          <Button variant="contained" startIcon={<AddIcon />} onClick={handleCreate}>
            Nouveau transfert
          </Button>
        </RequireAdmin>
      </Box>

      {/* Filtres */}
      <Paper sx={{ p: 2, mb: 2 }}>
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} flexWrap="wrap">
          <TextField
            select
            label="Type"
            size="small"
            value={filterType}
            onChange={(e) => handleFilterChange(setFilterType)(e.target.value)}
            sx={{ minWidth: 140 }}
          >
            <MenuItem value="">Tous</MenuItem>
            {TYPES.map((t) => (
              <MenuItem key={t} value={t}>{t}</MenuItem>
            ))}
          </TextField>

          <TextField
            label="Club destination"
            size="small"
            value={filterClub}
            onChange={(e) => handleFilterChange(setFilterClub)(e.target.value)}
            sx={{ minWidth: 200 }}
          />

          <TextField
            label="Date debut"
            type="date"
            size="small"
            value={filterDateDebut}
            onChange={(e) => handleFilterChange(setFilterDateDebut)(e.target.value)}
            slotProps={{ inputLabel: { shrink: true } }}
            sx={{ minWidth: 160 }}
          />

          <TextField
            label="Date fin"
            type="date"
            size="small"
            value={filterDateFin}
            onChange={(e) => handleFilterChange(setFilterDateFin)(e.target.value)}
            slotProps={{ inputLabel: { shrink: true } }}
            sx={{ minWidth: 160 }}
          />

          <Button variant="outlined" startIcon={<ClearIcon />} onClick={handleReset}>
            Reinitialiser
          </Button>
        </Stack>
      </Paper>

      <TransfertList
        transferts={transferts}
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
      />

      <TransfertForm
        open={Boolean(formState)}
        mode={formState?.mode}
        initialTransfert={formState?.transfert}
        onClose={handleCloseForm}
        onSuccess={handleFormSuccess}
      />

      <ConfirmDialog
        open={Boolean(transfertToDelete)}
        title="Supprimer le transfert ?"
        message={
          transfertToDelete
            ? `Confirmer la suppression de ce transfert ${transfertToDelete.type} ? Cette action est irreversible.`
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
          setTransfertToDelete(null)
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
