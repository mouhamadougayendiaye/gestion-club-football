// useDebounce : hook generique pour "retarder" une valeur.
//
// Usage :
//   const [search, setSearch] = useState('')          // mis a jour a chaque touche
//   const debouncedSearch = useDebounce(search, 300)  // mis a jour 300ms apres la derniere touche
//
// On utilise ENSUITE debouncedSearch dans la queryKey, pas search.
//
// MECANISME :
//   - A chaque changement de la valeur source, on demarre un timer 300ms.
//   - Si la valeur source RE-change avant la fin du timer, on l'annule et on en redemarre un.
//   - Quand le timer arrive a son terme, on met a jour debouncedValue.
//   - Resultat : une seule mise a jour apres la fin de la frappe.

import { useState, useEffect } from 'react'

export function useDebounce(value, delay = 300) {
  // Etat local : la valeur "retardee".
  const [debouncedValue, setDebouncedValue] = useState(value)

  useEffect(() => {
    // setTimeout retourne un identifiant qu'on stocke pour pouvoir l'annuler.
    const timer = setTimeout(() => {
      setDebouncedValue(value)
    }, delay)

    // Cleanup : si value change AVANT que le timer s'execute, on l'annule.
    // POURQUOI ? Sinon on aurait plein de timers en cours, chacun mettant a jour debouncedValue
    // -> pire que ne pas debouncer du tout.
    return () => clearTimeout(timer)
  }, [value, delay])

  return debouncedValue
}
