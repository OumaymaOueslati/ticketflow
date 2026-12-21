# ms-utilisateur-service

**Port** : 8081 · **Responsable** : Nouha Fahem

Gère les comptes (client, organisateur, administrateur) et délivre les jetons JWT. Les mots de passe sont hachés avec BCrypt. Base : `db_utilisateur`.

## API
| Méthode | URL | Rôle |
|---|---|---|
| POST | /auth/register | Inscription (CLIENT par défaut, ORGANISATEUR possible) |
| POST | /auth/login | Connexion, renvoie le token JWT |
| GET | /utilisateurs/{id} | Détail d'un utilisateur (sans mot de passe) |
| PUT | /utilisateurs/{id} | Modifier son propre compte |

## Communication
Aucun appel sortant. Appelé par ms-evenement-service (OpenFeign) pour vérifier le rôle d'un organisateur.

## Configuration
Les propriétés de ce service sont dans `config-repo/ms-utilisateur-service.properties` (Config Server).
Le secret JWT (`ticketflow.jwt.secret`) est commun avec la Gateway, dans `config-repo/application.properties`.
Comptes créés au démarrage : admin (id 1), organisateur (id 2), client (id 3).
