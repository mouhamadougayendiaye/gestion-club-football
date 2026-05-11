// ConfirmDialog : modal generique de confirmation.
//
// Usage :
//   <ConfirmDialog
//     open={Boolean(toDelete)}
//     title="Supprimer le joueur ?"
//     message={`Cette action est irreversible. ${toDelete?.nom} ${toDelete?.prenom}.`}
//     onConfirm={() => deleteMutation.mutate(toDelete.id)}
//     onCancel={() => setToDelete(null)}
//     loading={deleteMutation.isPending}
//     errorMessage={deleteMutation.error?.message}
//   />

import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions,
  Button,
  Alert,
} from '@mui/material'

export default function ConfirmDialog({
  open,                 // boolean : la modal est-elle ouverte ?
  title = 'Confirmer',
  message,              // texte principal
  confirmText = 'Confirmer',
  cancelText = 'Annuler',
  confirmColor = 'error', // par defaut rouge (suppression)
  loading = false,      // desactive les boutons pendant l'appel
  errorMessage,         // si l'action a echoue, on affiche un Alert dedans
  onConfirm,
  onCancel,
}) {
  return (
    <Dialog
      open={open}
      // onClose declenche aussi sur Esc et clic en dehors -> on appelle onCancel.
      // Mais : disableEscapeKeyDown si loading pour eviter de fermer pendant la requete.
      onClose={loading ? undefined : onCancel}
      maxWidth="xs"
      fullWidth
    >
      <DialogTitle>{title}</DialogTitle>
      <DialogContent>
        {/* DialogContentText utilise la typographie standard pour le texte des modales. */}
        <DialogContentText>{message}</DialogContentText>

        {/* Affichage de l'erreur si presente. mt:2 = marge top. */}
        {errorMessage && (
          <Alert severity="error" sx={{ mt: 2 }}>
            {errorMessage}
          </Alert>
        )}
      </DialogContent>
      <DialogActions>
        <Button onClick={onCancel} disabled={loading}>
          {cancelText}
        </Button>
        <Button
          onClick={onConfirm}
          color={confirmColor}
          variant="contained"
          disabled={loading}
        >
          {loading ? 'Suppression...' : confirmText}
        </Button>
      </DialogActions>
    </Dialog>
  )
}
