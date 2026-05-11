// JoueurList : table MUI affichant une page de joueurs.
//
// PRINCIPE "presentational component" :
// Ce composant ne fait PAS d'appel API lui-meme. Il recoit les donnees en props.
// La page Joueurs (parent) gere la query et passe le resultat ici.
// Avantage : reutilisable + testable + responsabilite unique.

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

// Map enum -> couleur MUI. Reutilise sur le dashboard aussi.
const SITUATION_COLORS = {
  ACTIF: 'success',
  BLESSE: 'error',
  SUSPENDU: 'warning',
  PRET: 'info',
  TRANSFERE: 'default',
}

// Map enum -> couleur MUI pour les postes.
const POSTE_COLORS = {
  GARDIEN: 'warning',
  DEFENSEUR: 'info',
  MILIEU: 'primary',
  ATTAQUANT: 'error',
}

export default function JoueurList({
  joueurs,           // tableau de joueurs (deja extrait de la Page<>)
  totalElements,     // nb total dans la base (pour la pagination)
  page,              // page courante (0-indexed)
  rowsPerPage,       // taille de page
  isLoading,
  isError,
  onPageChange,      // callback (newPage)
  onRowsPerPageChange, // callback (newSize)
  onEdit,            // callback (joueur)
  onDelete,          // callback (joueur)
}) {
  // Cas erreur : on affiche un message simple.
  if (isError) {
    return (
      <Paper sx={{ p: 2 }}>
        <Typography color="error">Erreur de chargement des joueurs.</Typography>
      </Paper>
    )
  }

  // Cas chargement initial : spinner. On ne l'affiche QUE si on n'a aucune data en cache.
  // Avec placeholderData, lors d'un changement de page, l'ancienne data est gardee donc isLoading=false.
  if (isLoading && joueurs.length === 0) {
    return <Spinner />
  }

  return (
    <Paper>
      {/* TableContainer : zone scrollable horizontalement sur mobile. */}
      <TableContainer>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Numero</TableCell>
              <TableCell>Nom</TableCell>
              <TableCell>Prenom</TableCell>
              <TableCell>Age</TableCell>
              <TableCell>Nationalite</TableCell>
              <TableCell>Poste</TableCell>
              <TableCell>Situation</TableCell>
              <TableCell>Equipe</TableCell>
              <TableCell align="right">Actions</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {/* Cas vide */}
            {joueurs.length === 0 ? (
              <TableRow>
                {/* colSpan=9 : la cellule s'etend sur toutes les colonnes. */}
                <TableCell colSpan={9} align="center">
                  <Box sx={{ py: 4, color: 'text.secondary' }}>
                    Aucun joueur trouve.
                  </Box>
                </TableCell>
              </TableRow>
            ) : (
              // hover -> highlight au survol
              joueurs.map((j) => (
                <TableRow key={j.id} hover>
                  <TableCell>{j.numero}</TableCell>
                  <TableCell>{j.nom}</TableCell>
                  <TableCell>{j.prenom}</TableCell>
                  <TableCell>{j.age}</TableCell>
                  <TableCell>{j.nationalite}</TableCell>
                  <TableCell>
                    <Chip
                      label={j.poste}
                      size="small"
                      color={POSTE_COLORS[j.poste] || 'default'}
                      variant="outlined"
                    />
                  </TableCell>
                  <TableCell>
                    <Chip
                      label={j.situation}
                      size="small"
                      color={SITUATION_COLORS[j.situation] || 'default'}
                    />
                  </TableCell>
                  <TableCell>{j.equipeNom || '-'}</TableCell>

                  {/* Colonne Actions : 2 icones, visibles uniquement pour les ADMIN. */}
                  <TableCell align="right">
                    <RequireAdmin>
                      <Tooltip title="Modifier">
                        <IconButton size="small" onClick={() => onEdit(j)}>
                          <EditIcon fontSize="small" />
                        </IconButton>
                      </Tooltip>
                      <Tooltip title="Supprimer">
                        <IconButton
                          size="small"
                          color="error"
                          onClick={() => onDelete(j)}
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

      {/* Pagination : composant MUI dedie. Il gere "x-y of N" et les boutons prev/next. */}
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