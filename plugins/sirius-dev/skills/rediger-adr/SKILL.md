---
name: rediger-adr
description: Consigne une décision d'architecture de PRI-SAIN dans docs/adr.md. À utiliser dès qu'on fait un choix structurant (bibliothèque, organisation du code, schéma, sécurité, infrastructure, pipeline) ou qu'on revient sur une décision passée.
---

# Rédiger un ADR

1. **Ouvrir `docs/adr.md`** et prendre le numéro suivant (`ADR-<nnn>`).
2. **Ajouter l'ADR à la fin**, avec ce modèle :

   ```markdown
   ## ADR-<nnn> · <Titre court de la décision>

   - **Date** : AAAA-MM-JJ
   - **Statut** : Acceptée
   - **Contexte** : le problème et ses contraintes.
   - **Décision** : ce qu'on fait, en une ou deux phrases.
   - **Alternatives écartées** : chaque option et pourquoi elle n'a pas été retenue.
   - **Conséquences** : ce que ça change, ce que ça coûte, ce qu'il faut faire ensuite.
   ```

3. **Ne jamais effacer ni réécrire** un ADR existant. Si une décision change, écrire un nouvel ADR, et passer l'ancien en « Statut : Remplacée par ADR-<nnn> » (seule modification autorisée).
4. **Une décision par ADR**, rédigée en français, sans secret ni adresse sensible.
5. Mentionner l'ADR dans la description de la pull request qui l'introduit.
