// TransfertList : table paginee des transferts.

import {
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TablePagination,
  TableRow,
  Paper,
  Chip,
  IconButton,
  Tooltip,
  Box,
  Typography,
} from '@mui/material'
import EditIcon from '@mui/icons-material/Edit'
import DeleteIcon from '@mui/icons-material/Delete'

import RequireAdmin from '../common/RequireAdmin'
import Spinner from '../common/Spinner'

const TYPE_COLORS = {
  PRET: 'info',
  VENTE: 'success',
}

// Helper : formatte le montant en EUR sans decimales (ex: "1 500 000 €").
// Intl.NumberFormat est natif et locale-aware.
const formatMontant = (montant) =>
  new Intl.NumberFormat('fr-FR', {
    style: 'currency',
    currency: 'EUR',
    maximumFractionDigits: 0,
  }).format(montant ?? 0)

export default function TransfertList({
  transferts,
  totalElements,
  page,
  rowsPerPage,
  isLoading,
  isError,
  onPageChange,
  onRowsPerPageChange,
  onEdit,
  onDelete,
}) {
  if (isError) {
    return (
      <Paper sx={{ p: 2 }}>
        <Typography color="error">Erreur de chargement des transferts.</Typography>
      </Paper>
    )
  }

  if (isLoading && transferts.length === 0) {
    return <Spinner />
  }

  return (
    <Paper>
      <TableContainer>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Joueur</TableCell>
              <TableCell>Type</TableCell>
              <TableCell>Club destination</TableCell>
              <TableCell>Montant</TableCell>
              <TableCell>Duree (mois)</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {transferts.length === 0 ? (
              <TableRow>
                <TableCell colSpan={7} align="center">
                  <Box sx={{ py: 4, color: 'text.secondary' }}>
                    Aucun transfert trouve.
                  </Box>
                </TableCell>
              </TableRow>
            ) : (
              transferts.map((t) => (
                <TableRow key={t.id} hover>
                  <TableCell>{t.dateTransfert}</TableCell>
                  <TableCell>
                    {t.joueurNom
                      ? `${t.joueurPrenom ?? ''} ${t.joueurNom}`.trim()
                      : '-'}
                  </TableCell>
                  <TableCell>
                    <Chip
                      label={t.type}
                      size="small"
                      color={TYPE_COLORS[t.type] || 'default'}
                    />
                  </TableCell>
                  <TableCell>{t.clubDestination}</TableCell>
                  <TableCell>{formatMontant(t.montant)}</TableCell>
                  <TableCell>
                    {/* La duree n'a de sens que pour un PRET. */}
                    {t.type === 'PRET' ? t.duree : '-'}
                  </TableCell>
                  <TableCell align="right">
                    <RequireAdmin>
                      <Tooltip title="Modifier">
                        <IconButton size="small" onClick={() => onEdit(t)}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Supprimer">
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => onDelete(t)}
                        >
                          <DeleteIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                    </RequireAdmin>
                  </TableCell>
                </TableRow>
              ))
            )}
          </TableBody>
        </Table>
      </TableContainer>

      <TablePagination
        component="div"
        count={totalElements}
        page={page}
        onPageChange={(_, newPage) => onPageChange(newPage)}
        rowsPerPage={rowsPerPage}
        onRowsPerPageChange={(e) => onRowsPerPageChange(parseInt(e.target.value, 10))}
        rowsPerPageOptions={[10, 25, 50, 100]}
        labelRowsPerPage="Lignes par page :"
        labelDisplayedRows={({ from, to, count }) => `${from}-${to} sur ${count}`}
      />
    </Paper>
  )
}
