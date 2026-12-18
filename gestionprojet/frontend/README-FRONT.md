# Front – Gestion de projets Agile (React + Vite)

## Lancer
1. Démarrer le back-end : `mvn spring-boot:run` (port 8080, MySQL actif).
2. Dans ce dossier : `npm install` puis `npm run dev`
3. Ouvrir http://localhost:5173

Le proxy Vite (`vite.config.js`) redirige `/api` vers `http://localhost:8080` : aucune config CORS nécessaire en développement.

## Fonctionnalités
- Projets : liste, création.
- Product Backlog : création, renommage, suppression.
- Epics : création, modification, suppression.
- User stories : création, modification, suppression, filtres (priorité, statut, epic),
  priorisation MoSCoW (PATCH), vue Tableau avec glisser-déposer entre statuts, vue Liste.

## Production
`npm run build` génère `dist/`. Pour l'héberger séparément du back-end, ajoutez une config CORS côté Spring Boot.
