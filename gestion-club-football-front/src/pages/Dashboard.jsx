// Dashboard : vue d'ensemble du club.
// 3 sections :
//   1. Compteurs (joueurs, equipes, matchs)
//   2. Joueurs par situation (ACTIF, BLESSE...)
//   3. Derniers matchs joues

import {
  Box,
  Grid,
  Typography,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Chip,
  Alert,
  LinearProgress,
} from '@mui/material'
import GroupIcon from '@mui/icons-material/Group'
import ShieldIcon from '@mui/icons-material/Shield'
import EventIcon from '@mui/icons-material/Event'

import StatCard from '../components/common/StatCard'
import Spinner from '../components/common/Spinner'
import { useJoueurs } from '../hooks/useJoueurs'
import { useEquipes } from '../hooks/useEquipes'
import { useMatchs, useMatchsPasses } from '../hooks/useMatchs'

// Couleurs des situations (reutilisables aussi sur la page Joueurs).
// POURQUOI une map ? Pour mapper enum -> couleur MUI en O(1) au lieu d'un switch.
const SITUATION_COLORS = {
  ACTIF: 'success',
  BLESSE: 'error',
  SUSPENDU: 'warning',
  PRET: 'info',
  TRANSFERE: 'default',
}

// Liste ordonnee des situations a afficher.
// POURQUOI hors du composant ? Constante non liee au render -> evite recreation a chaque render.
const SITUATIONS = ['ACTIF', 'BLESSE', 'SUSPENDU', 'PRET', 'TRANSFERE']

export default function Dashboard() {
  // 4 hooks React Query en parallele : ils s'executent en meme temps,
  // et chaque section affiche son propre etat de chargement.
  const joueursQuery = useJoueurs()
  const equipesQuery = useEquipes()
  const matchsQuery = useMatchs()
  const matchsPassesQuery = useMatchsPasses()

  // Si l'une des requetes est en erreur, on prefere afficher un message global
  // plutot que des "0" trompeurs. On combine les erreurs en une seule.
  const anyError =
    joueursQuery.isError ||
    equipesQuery.isError ||
    matchsQuery.isError ||
    matchsPassesQuery.isError

  if (anyError) {
    return (
      <Alert severity="error">
        Erreur de chargement des donnees. Verifie que le backend Spring Boot est demarre.
      </Alert>
    )
  }

  // Donnees brutes (peuvent etre undefined pendant le 1er load).
  // /api/joueurs renvoie une Page<> -> on prend .content pour le tableau,
  // et on lit .totalElements pour le compteur reel (au cas ou on ne charge qu'une page).
  // ?? [] et ?? 0 : fallbacks pour eviter "Cannot read length of undefined".
  const joueurs = joueursQuery.data?.content ?? []
  const totalJoueurs = joueursQuery.data?.totalElements ?? 0
  const equipes = equipesQuery.data ?? []
  const matchs = matchsQuery.data ?? []
  const matchsPasses = matchsPassesQuery.data ?? []

  // Group by situation : on parcourt les joueurs UNE FOIS et on compte chaque situation.
  // POURQUOI pas joueurs.filter().length pour chaque situation ?
  // -> Plus efficace : O(n) au lieu de O(5n). Pour 1000 joueurs ca compte.
  const countsBySituation = SITUATIONS.reduce((acc, s) => {
    acc[s] = 0
    return acc
  }, {})
  joueurs.forEach((j) => {
    if (countsBySituation[j.situation] !== undefined) {
      countsBySituation[j.situation]++
    }
  })

  return (
    <>
      <Typography variant="h1" sx={{ mb: 3 }}>
        Dashboard
      </Typography>

      {/* === SECTION 1 : compteurs === */}
      {/* Grid container : grille responsive. spacing=2 -> 16px entre les cartes.
          MUI v7+ : la prop "item" a disparu, on utilise size={{ xs:12, sm:4 }}.
          xs=12 -> sur mobile, 1 carte par ligne (12/12 colonnes).
          sm=4  -> sur ecran moyen+, 3 cartes par ligne (4+4+4 = 12). */}
      <Grid container spacing={2} sx={{ mb: 4 }}>
        <Grid size={{ xs: 12, sm: 4 }}>
          {joueursQuery.isLoading ? (
            <Spinner />
          ) : (
            <StatCard
              label="Joueurs"
              value={totalJoueurs}
              icon={<GroupIcon />}
              color="primary.main"
            />
          )}
        </Grid>

        <Grid size={{ xs: 12, sm: 4 }}>
          {equipesQuery.isLoading ? (
            <Spinner />
          ) : (
            <StatCard
              label="Equipes"
              value={equipes.length}
              icon={<ShieldIcon />}
              color="secondary.main"
            />
          )}
        </Grid>

        <Grid size={{ xs: 12, sm: 4 }}>
          {matchsQuery.isLoading ? (
            <Spinner />
          ) : (
            <StatCard
              label="Matchs"
              value={matchs.length}
              icon={<EventIcon />}
              color="warning.main"
            />
          )}
        </Grid>
      </Grid>

      {/* === SECTION 2 : joueurs par situation === */}
      <Grid container spacing={2}>
        <Grid size={{ xs: 12, md: 5 }}>
          <Paper sx={{ p: 2, height: '100%' }}>
            <Typography variant="h2" sx={{ mb: 2 }}>
              Joueurs par situation
            </Typography>

            {joueursQuery.isLoading ? (
              <Spinner />
            ) : joueurs.length === 0 ? (
              <Typography color="text.secondary">Aucun joueur enregistre.</Typography>
            ) : (
              SITUATIONS.map((situation) => {
                const count = countsBySituation[situation]
                // Pourcentage pour la barre de progression. 0 si pas de joueurs (eviter div par 0).
                const percent = joueurs.length > 0 ? (count / joueurs.length) * 100 : 0
                return (
                  <Box key={situation} sx={{ mb: 1.5 }}>
                    <Box sx={{ display: 'flex', justifyContent: 'space-between', mb: 0.5 }}>
                      <Chip
                        label={situation}
                        color={SITUATION_COLORS[situation]}
                        size="small"
                      />
                      <Typography variant="body2">
                        {count} ({percent.toFixed(0)}%)
                      </Typography>
                    </Box>
                    {/* LinearProgress = barre de progression visuelle.
                        variant="determinate" -> barre fixe (vs animee). */}
                    <LinearProgress
                      variant="determinate"
                      value={percent}
                      color={SITUATION_COLORS[situation] === 'default' ? 'primary' : SITUATION_COLORS[situation]}
                    />
                  </Box>
                )
              })
            )}
          </Paper>
        </Grid>

        {/* === SECTION 3 : derniers matchs joues === */}
        <Grid size={{ xs: 12, md: 7 }}>
          <Paper sx={{ p: 2, height: '100%' }}>
            <Typography variant="h2" sx={{ mb: 2 }}>
              Derniers matchs
            </Typography>

            {matchsPassesQuery.isLoading ? (
              <Spinner />
            ) : matchsPasses.length === 0 ? (
              <Typography color="text.secondary">Aucun match termine.</Typography>
            ) : (
              <Table size="small">
                <TableHead>
                  <TableRow>
                    <TableCell>Date</TableCell>
                    <TableCell>Lieu</TableCell>
                    <TableCell>Score</TableCell>
                    <TableCell>Resultat</TableCell>
                  </TableRow>
                </TableHead>
                <TableBody>
                  {/* slice(0, 5) -> on n'affiche que les 5 derniers (pas TOUS sur le dashboard).
                      POURQUOI pas slice cote backend ? Notre endpoint actuel ne supporte pas limit.
                      C'est OK pour quelques dizaines de matchs, a optimiser si on en a 10000. */}
                  {matchsPasses.slice(0, 5).map((m) => (
                    <TableRow key={m.id}>
                      <TableCell>{m.dateMatch}</TableCell>
                      <TableCell>{m.lieu}</TableCell>
                      <TableCell>
                        {/* Score peut etre null si pas encore enregistre. */}
                        {m.score
                          ? `${m.score.butsDomicile} - ${m.score.butsVisiteur}`
                          : '-'}
                      </TableCell>
                      <TableCell>
                        {m.score?.resultat ? (
                          <Chip
                            label={m.score.resultat}
                            size="small"
                            color={
                              m.score.resultat === 'VICTOIRE'
                                ? 'success'
                                : m.score.resultat === 'DEFAITE'
                                ? 'error'
                                : 'default'
                            }
                          />
                        ) : (
                          '-'
                        )}
                      </TableCell>
                    </TableRow>
                  ))}
                </TableBody>
              </Table>
            )}
          </Paper>
        </Grid>
      </Grid>
    </>
  )
}
