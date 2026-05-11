// App.jsx : configuration du routeur.
//
// Architecture des routes :
//   /             -> ProtectedRoute (garde) > Layout > Dashboard
//   /joueurs      -> ProtectedRoute > Layout > Joueurs
//   ...
//   *             -> NotFound (pas de garde, pas de Layout)

import { Routes, Route } from 'react-router-dom'

import Layout from './components/layout/Layout'
import ProtectedRoute from './components/common/ProtectedRoute'
import Dashboard from './pages/Dashboard'
import Joueurs from './pages/Joueurs'
import Equipes from './pages/Equipes'
import Matchs from './pages/Matchs'
import Transferts from './pages/Transferts'
import NotFound from './pages/NotFound'  

function App() {
  return (
    <Routes>
      {/* On enveloppe Layout dans ProtectedRoute :
          - non connecte -> page d'accueil avec bouton "Se connecter"
          - connecte    -> Layout (Navbar + Sidebar + Outlet) qui rend les sous-routes */}
      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<Dashboard />} />
        <Route path="joueurs" element={<Joueurs />} />
        <Route path="equipes" element={<Equipes />} />
        <Route path="matchs" element={<Matchs />} />
        <Route path="transferts" element={<Transferts />} />
      </Route>

      {/* 404 : volontairement HORS du ProtectedRoute pour qu'elle soit accessible meme deconnecte. */}
      <Route path="*" element={<NotFound />} />
    </Routes>
  )
}

export default App
