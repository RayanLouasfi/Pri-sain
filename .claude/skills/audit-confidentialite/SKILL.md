---
name: audit-confidentialite
description: Journal d'audit et confidentialité des données de santé dans PRI-SAIN V2. À utiliser pour toute action sensible (dossier médical, comptes, seuils, traitement d'alerte) et pour tout code qui lit ou écrit le journal d'audit.
---

# Audit et confidentialité

## Journal d'audit : qui, quoi, quand
- Chaque entrée contient : **utilisateur** (identité + rôle), **action** (type), **objet concerné** (ex. détenu, alerte, compte), **horodatage** (`timestamptz`, posé par le serveur), détails utiles.
- **Jamais modifiable** : pas d'`update` ni de `delete` exposés (repository en insertion/lecture seule, pas d'endpoint de modification). Le schéma peut renforcer la garantie (voir `migration-flyway`).
- L'écriture est faite dans la couche **service**, dans la même transaction que l'action tracée.

## À tracer au minimum (à valider avec l'équipe)
- Consultation et modification du dossier médical (dont la température).
- Création, modification, suppression de comptes ; changements de rôle.
- Changement des seuils.
- Passage d'une alerte d'état en état (avec l'utilisateur et la note).
- Suppression d'un détenu, association/dissociation d'un bracelet.
- Connexions échouées.

## Confidentialité
- Données de santé : accès réservé aux rôles autorisés, vérifié côté back (jamais seulement côté interface).
- Ne jamais écrire de données de santé ni de mots de passe dans les logs applicatifs.
- Mots de passe hachés (BCrypt), jamais renvoyés dans un DTO.
- Les DTO n'exposent que les champs nécessaires au rôle appelant.
- Accès au journal d'audit réservé à l'administrateur.
