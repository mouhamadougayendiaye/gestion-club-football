// Page Joueurs : orchestre filtres + liste paginee.
//
// PRINCIPE "container component" :
// Ce composant gere l'etat (filtres, page, etc.) et fait l'appel API via useJoueurs().
// Il delegue l'affichage de la table au composant <JoueurList>.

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
import SearchIcon from '@mui/icons-material/Search'
import ClearIcon from '@mui/icons-material/Clear'

import { useJoueurs, useDeleteJoueur } from '../hooks/useJoueurs'
import { useDebounce } from '../hooks/useDebounce'
import JoueurList from '../components/joueurs/JoueurList'
import JoueurForm from '../components/joueurs/JoueurForm'
import RequireAdmin from '../components/common/RequireAdmin'
import ConfirmDialog from '../components/common/ConfirmDialog'

// Listes des enums en dur cote front. Doivent matcher le backend.
// POURQUOI pas un fetch des enums ? Ils ne changent pas a chaque deploiement,
// la duplication est minime et evite un appel API inutile.
const POSTES = ['GARDIEN', 'DEFENSEUR', 'MILIEU', 'ATTAQUANT']
const SITUATIONS = ['ACTIF', 'BLESSE', 'SUSPENDU', 'PRET', 'TRANSFERE']

export default function Joueurs() {
  // === Etats locaux pour pagination + filtres ===
  // 1 useState par filtre. POURQUOI pas un seul objet ?
  // -> Plus simple a manipuler ; chaque setter ne touche qu'un champ ; pas de bug "spread" oublie.
  const [page, setPage] = useState(0)
  const [rowsPerPage, setRowsPerPage] = useState(10)
  const [searchNom, setSearchNom] = useState('')
  const [filterPoste, setFilterPoste] = useState('')
  const [filterSituation, setFilterSituation] = useState('')

  // On debounce le champ recherche : la valeur source change a chaque touche,
  // mais on n'envoie la requete que 300ms apres la derniere frappe.
  const debouncedSearchNom = useDebounce(searchNom, 300)

  // === Appel API via hook ===
  // On passe TOUS les filtres + pagination au hook.
  // Quand un filtre change, la queryKey change -> React Query refetch automatiquement.
  const { data, isLoading, isError } = useJoueurs({
    nom: debouncedSearchNom || undefined, // <-- valeur debouncee, plus la live "searchNom"
    poste: filterPoste || undefined,
    situation: filterSituation || undefined,
    page,
    size: rowsPerPage,
  })

  // Donnees extraites de la Page<>. Fallback pour le 1er render.
  const joueurs = data?.content ?? []
  const totalElements = data?.totalElements ?? 0

  // Callback : reset page a 0 quand on filtre (sinon on pourrait etre sur p.5 d'un resultat de 2 pages).
  const handleFilterChange = (setter) => (value) => {
    setter(value)
    setPage(0)
  }

  // Reset complet des filtres.
  const handleReset = () => {
    setSearchNom('')
    setFilterPoste('')
    setFilterSituation('')
    setPage(0)
  }

  // === Etats pour la modal de suppression ===
  const [joueurToDelete, setJoueurToDelete] = useState(null)

  // === Etats pour le formulaire (create + edit unifie) ===
  // formState = null = modal fermee
  //           = { mode: 'create' }       -> creation (form vide)
  //           = { mode: 'edit', joueur } -> modification (form pre-rempli)
  // POURQUOI un seul state pour les 2 ? Plus simple : impossible d'ouvrir 2 modaux en meme temps.
  const [formState, setFormState] = useState(null)

  // Snackbar = petite notification "toast" en bas de l'ecran.
  const [snackbar, setSnackbar] = useState(null)

  // Hook de mutation pour la suppression.
  const deleteMutation = useDeleteJoueur()

  // === Callbacks ===
  const handleEdit = (joueur) => {
    setFormState({ mode: 'edit', joueur })
  }
  const handleCreate = () => {
    setFormState({ mode: 'create' })
  }
  const handleCloseForm = () => {
    setFormState(null)
  }
  // Appele par le formulaire apres une mutation reussie.
  const handleFormSuccess = (message) => {
    setFormState(null)
    setSnackbar({ severity: 'success', message })
  }

  // Ouvre la modal en stockant le joueur cible.
  const handleDelete = (joueur) => {
    setJoueurToDelete(joueur)
  }

  // Confirmation : on declenche la mutation. mutate() retourne immediatement,
  // mais on passe { onSuccess, onError } pour reagir.
  const handleConfirmDelete = () => {
    if (!joueurToDelete) return
    deleteMutation.mutate(joueurToDelete.id, {
      onSuccess: () => {
        setSnackbar({
          severity: 'success',
          message: `${joueurToDelete.prenom} ${joueurToDelete.nom} a ete supprime.`,
        })
        setJoueurToDelete(null) // ferme la modal
      },
      // onError n'est pas indispensable : on affiche l'erreur DANS la modal via deleteMutation.error.
      // Mais on peut aussi mettre un fallback ici si on veut.
    })
  }

  return (
    <>
      {/* === Header : titre + bouton "Nouveau" (admin only) === */}
      <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 3 }}>
        <Typography variant="h1">Joueurs</Typography>
        <RequireAdmin>
          <Button
            variant="contained"
            startIcon={<AddIcon />}
            onClick={handleCreate}
          >
            Nouveau joueur
          </Button>
        </RequireAdmin>
      </Box>

      {/* === Filtres === */}
      <Paper sx={{ p: 2, mb: 2 }}>
        {/* Stack direction="row" : aligne les filtres horizontalement. spacing=2 = 16px entre. */}
        <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
          <TextField
            label="Rechercher par nom"
            size="small"
            value={searchNom}
            onChange={(e) => handleFilterChange(setSearchNom)(e.target.value)}
            // slotProps.input : nouvelle API MUI v9 pour customiser l'<input>.
            // startAdornment : icone a l'interieur du champ (a gauche).
            slotProps={{
              input: {
                startAdornment: <SearchIcon sx={{ mr: 1, color: 'text.secondary' }} />,
              },
            }}
            sx={{ minWidth: 240 }}
          />

          {/* Select MUI = TextField avec select=true. Plus court que <Select> isole. */}
          <TextField
            select
            label="Poste"
            size="small"
            value={filterPoste}
            onChange={(e) => handleFilterChange(setFilterPoste)(e.target.value)}
            sx={{ minWidth: 160 }}
          >
            <MenuItem value="">Tous</MenuItem>
            {POSTES.map((p) => (
              <MenuItem key={p} value={p}>{p}</MenuItem>
            ))}
          </TextField>

          <TextField
            select
            label="Situation"
            size="small"
            value={filterSituation}
            onChange={(e) => handleFilterChange(setFilterSituation)(e.target.value)}
            sx={{ minWidth: 160 }}
          >
            <MenuItem value="">Toutes</MenuItem>
            {SITUATIONS.map((s) => (
              <MenuItem key={s} value={s}>{s}</MenuItem>
            ))}
          </TextField>

          {/* Bouton reset, a droite avec marginLeft auto. */}
          <Button
            variant="outlined"
            startIcon={<ClearIcon />}
            onClick={handleReset}
            sx={{ alignSelf: { xs: 'stretch', sm: 'auto' } }}
          >
            Reinitialiser
          </Button>
        </Stack>
      </Paper>

      {/* === Liste === */}
      <JoueurList
        joueurs={joueurs}
        totalElements={totalElements}
        page={page}
        rowsPerPage={rowsPerPage}
        isLoading={isLoading}
        isError={isError}
        onPageChange={setPage}
        onRowsPerPageChange={(newSize) => {
          setRowsPerPage(newSize)
          setPage(0) // toujours revenir a la page 0 quand on change la taille
        }}
        onEdit={handleEdit}
        onDelete={handleDelete}
      />

      {/* === Modal formulaire create / edit === */}
      <JoueurForm
        open={Boolean(formState)}
        mode={formState?.mode}
        initialJoueur={formState?.joueur}
        onClose={handleCloseForm}
        onSuccess={handleFormSuccess}
      />

      {/* === Modal de confirmation suppression === */}
      {/* open est calcule a partir de joueurToDelete : non-null = ouvert. */}
      <ConfirmDialog
        open={Boolean(joueurToDelete)}
        title="Supprimer le joueur ?"
        message={
          joueurToDelete
            ? `Confirmer la suppression de ${joueurToDelete.prenom} ${joueurToDelete.nom} ? Cette action est irreversible.`
            : ''
        }
        confirmText="Supprimer"
        loading={deleteMutation.isPending}
        // On affiche un message d'erreur lisible. error.response?.data?.message si Spring renvoie un body, sinon error.message.
        errorMessage={
          deleteMutation.isError
            ? deleteMutation.error?.response?.data?.message || deleteMutation.error?.message
            : null
        }
        onConfirm={handleConfirmDelete}
        onCancel={() => {
          setJoueurToDelete(null)
          deleteMutation.reset() // efface l'erreur si on rouvre la modal plus tard
        }}
      />

      {/* === Snackbar : notification de succes === */}
      <Snackbar
        open={Boolean(snackbar)}
        autoHideDuration={3000}
        onClose={() => setSnackbar(null)}
        anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
      >
        {/* Le Snackbar attend UN element enfant. On gere le cas null avec un fragment vide. */}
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
