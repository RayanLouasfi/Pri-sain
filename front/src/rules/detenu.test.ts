import { describe, expect, it } from 'vitest'
import { saisieComplete } from './detenu'

describe('saisie d’un détenu', () => {
  it('est complète quand les trois champs sont remplis', () => {
    expect(saisieComplete({ nom: 'Martin', prenom: 'Jean', numeroEcrou: 'EC-1' })).toBe(true)
  })

  it('est incomplète si un champ ne contient que des espaces', () => {
    expect(saisieComplete({ nom: 'Martin', prenom: '  ', numeroEcrou: 'EC-1' })).toBe(false)
  })
})
