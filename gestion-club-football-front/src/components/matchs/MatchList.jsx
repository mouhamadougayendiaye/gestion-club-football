// MatchList : table des matchs.
// Score affiche dans une colonne dediee (visible si match termine).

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
import SwapHorizIcon from '@mui/icons-material/SwapHoriz'
import SportsScoreIcon from '@mui/icons-material/SportsScore'

import RequireAdmin from '../common/RequireAdmin'
import Spinner from '../common/Spinner'

const STATUT_COLORS = {
  PROGRAMME: 'info',
  EN_COURS: 'warning',
  TERMINE: 'success',
}

const TYPE_COLORS = {
  AMICAL: 'default',
  CHAMPIONNAT: 'primary',
  COUPE: 'secondary',
}

const RESULTAT_COLORS = {
  VICTOIRE: 'success',
  DEFAITE: 'error',
  NUL: 'default',
}

export default function MatchList({
  matchs,
  totalElements,
  page,
  rowsPerPage,
  isLoading,
  isError,
  onPageChange,
  onRowsPerPageChange,
  onEdit,
  onDelete,
  onChangeStatut,
  onEditScore,
}) {
  if (isError) {
    return (
      <Paper sx={{ p: 2 }}>
        <Typography color="error">Erreur de chargement des matchs.</Typography>
      </Paper>
    )
  }

  if (isLoading && matchs.length === 0) {
    return <Spinner />
  }

  return (
    <Paper>
      <TableContainer>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Lieu</TableCell>
              <TableCell>Statut</TableCell>
              <TableCell>Entraineur</TableCell>
              <TableCell>Score</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {matchs.length === 0 ? (
              <TableRow>
                <TableCell colSpan={6} align="center">
                  <Box sx={{ py: 4, color: 'text.secondary' }}>
                    Aucun match trouve.
                  </Box>
                </TableCell>
              </TableRow>
            ) : (
              matchs.map((m) => (
                <TableRow key={m.id} hover>
                  <TableCell>{m.dateMatch}</TableCell>
                  <TableCell>{m.lieu}</TableCell>
                  <TableCell>
                    <Chip
                      label={m.statut}
                      size="small"
                      color={STATUT_COLORS[m.statut] || 'default'}
                    />
                  </TableCell>
                  <TableCell>
                    {/* Concatene nom + prenom. Affiche '-' si pas d'entraineur (cas defensif). */}
                    {m.entraineurNom
                      ? `${m.entraineurPrenom ?? ''} ${m.entraineurNom}`.trim()
                      : '-'}
                  </TableCell>
                  <TableCell>
                    {m.score ? (
                      <Box sx={{ display: 'flex', alignItems: 'center', gap: 1 }}>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>
                          {m.score.butsDomicile} - {m.score.butsVisiteur}
                        </Typography>
                        {m.score.resultat && (
                          <Chip
                            label={m.score.resultat}
                            size="small"
                            color={RESULTAT_COLORS[m.score.resultat] || 'default'}
                          />
                        )}
                      </Box>
                    ) : (
                      <Typography variant="body2" color="text.secondary">
                        -
                      </Typography>
                    )}
                  </TableCell>
                  <TableCell align="right">
                    <RequireAdmin>
                      {/* Bouton score : visible uniquement pour les matchs TERMINE.
                          Tooltip varie selon que le score existe deja ou non. */}
                      {m.statut === 'TERMINE' && (
                        <Tooltip title={m.score ? 'Modifier le score' : 'Saisir le score'}>
                          <IconButton size="small" onClick={() => onEditScore(m)}>
                            <SportsScoreIcon fontSize="small" />
                          </IconButton>
                        </Tooltip>
                      )}
                      <Tooltip title="Changer le statut">
                        <IconButton size="small" onClick={() => onChangeStatut(m)}>
                          <SwapHorizIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Modifier">
                        <IconButton size="small" onClick={() => onEdit(m)}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Supprimer">
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => onDelete(m)}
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
