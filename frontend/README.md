# Front-end léger TicketFlow (Node.js + Express)

Une page web qui consomme les microservices :
- connexion JWT (3 comptes de test), catalogue des événements ;
- réserver, payer, voir le billet avec QR code, annuler (client) ;
- statistiques des ventes (administrateur) ;
- consultation de ms-paiement et ms-notification.

Le serveur Node (port 3000) sert la page et transmet les appels :
- `/api/**` → Gateway (8080), avec le token JWT ;
- `/paiements` → ms-paiement-service (8084) ;
- `/notifications` → ms-notification-service (8085).
Le navigateur appelle toujours localhost:3000, donc pas de problème de CORS.

## Lancer (TicketFlow doit tourner avec docker compose)

```
cd frontend
npm install
npm start
```
Puis ouvrir http://localhost:3000

## Option : dans Docker

Ajouter dans docker-compose.yml, sous `services:` :

```yaml
  frontend:
    build: ./frontend
    container_name: frontend
    ports:
      - "3000:3000"
    environment:
      GATEWAY_URL: http://gateway:8080
      PAIEMENT_URL: http://ms-paiement-service:8084
      NOTIFICATION_URL: http://ms-notification-service:8085
    depends_on:
      - gateway
```
