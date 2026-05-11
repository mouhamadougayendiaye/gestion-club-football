// EquipeList : table des equipes (sans pagination cote serveur).
// Categorie en chip coloree.

import {
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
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

const CATEGORIE_COLORS = {
  JEUNES: 'info',
  SENIOR: 'primary',
  RESERVE: 'default',
}

export default function EquipeList({
  equipes,
  isLoading,
  isError,
  onEdit,
  onDelete,
}) {
  if (isError) {
    return (
      <Paper sx={{ p: 2 }}>
        <Typography color="error">Erreur de chargement des equipes.</Typography>
      </Paper>
    )
  }

  if (isLoading && equipes.length === 0) {
    return <Spinner />
  }

  return (
    <Paper>
      <TableContainer>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Nom</TableCell>
              <TableCell>Annee de creation</TableCell>
              <TableCell>Categorie</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {equipes.length === 0 ? (
              <TableRow>
                <TableCell colSpan={4} align="center">
                  <Box sx={{ py: 4, color: 'text.secondary' }}>
                    Aucune equipe trouvee.
                  </Box>
                </TableCell>
              </TableRow>
            ) : (
              equipes.map((eq) => (
                <TableRow key={eq.id} hover>
                  <TableCell>{eq.nom}</TableCell>
                  <TableCell>{eq.anneeCreation}</TableCell>
                  <TableCell>
                    <Chip
                      label={eq.categorie}
                      size="small"
                      color={CATEGORIE_COLORS[eq.categorie] || 'default'}
                    />
                  </TableCell>
                  <TableCell align="right">
                    <RequireAdmin>
                      <Tooltip title="Modifier">
                        <IconButton size="small" onClick={() => onEdit(eq)}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Supprimer">
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => onDelete(eq)}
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
    </Paper>
  )
}
