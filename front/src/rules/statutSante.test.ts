import { describe, expect, it } from 'vitest'
import { etatConnexion, libelleEtat } from './statutSante'

describe('etatConnexion', () => {
  it('est en chargement tant que la requête n’a pas répondu', () => {
    expect(etatConnexion(true, undefined)).toBe('CHARGEMENT')
  })

  it('est connecté quand l’API répond OK', () => {
    expect(etatConnexion(false, 'OK')).toBe('CONNECTE')
  })

  it('est indisponible sans réponse valide', () => {
    expect(etatConnexion(false, undefined)).toBe('INDISPONIBLE')
  })
})

describe('libelleEtat', () => {
  it('donne un libellé lisible', () => {
    expect(libelleEtat('CONNECTE')).toBe('API connectée')
  })
})
