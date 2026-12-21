# gateway

**Port** : 8080 · **Responsable** : Oumayma Oueslati

Point d'entrée unique de TicketFlow. Route les requêtes `/api/...` vers les microservices (`lb://` via Eureka) et vérifie le JWT.

## API
| Route | Microservice | Accès |
|---|---|---|
| /api/auth/** | ms-utilisateur-service | Public |
| /api/utilisateurs/** | ms-utilisateur-service | Connecté |
| /api/evenements/** | ms-evenement-service | GET public, POST organisateur, validation administrateur |
| /api/reservations/** | ms-billetterie-service | Connecté (statistiques : administrateur) |

## Communication
`JwtAuthenticationFilter` (GlobalFilter) vérifie la signature et l'expiration du token, puis transmet l'identité aux services dans les en-têtes `X-User-Id`, `X-User-Email` et `X-User-Role`. Les en-têtes envoyés par le client sont supprimés pour empêcher l'usurpation. Sans token : 401, mauvais rôle : 403.

## Configuration
Les propriétés de ce service sont dans `config-repo/gateway.properties` (Config Server).
Routes dans `config-repo/gateway.properties`. ms-paiement et ms-notification ne sont pas exposés (services internes).
