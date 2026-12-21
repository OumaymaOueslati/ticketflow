# ms-evenement-service

**Port** : 8082 · **Responsable** : Nouha Fahem

Gère le catalogue des événements, leurs catégories de places, les prix et les places restantes. Base : `db_evenement`.

## API
| Méthode | URL | Rôle |
|---|---|---|
| GET | /evenements?ville=&date=&categorie= | Catalogue des événements validés, filtres optionnels |
| GET | /evenements/{id} | Détail d'un événement |
| GET | /evenements/en-attente | Événements à valider (administrateur) |
| POST | /evenements | Créer un événement (organisateur), statut EN_ATTENTE_VALIDATION |
| PUT | /evenements/{id}/validation | Valider ou refuser (administrateur) |
| PATCH | /evenements/{id}/categories/{catId}/places | Réserver (quantité > 0) ou libérer (quantité < 0) des places |

## Communication
OpenFeign vers ms-utilisateur-service pour vérifier le rôle de l'organisateur, avec un Circuit Breaker `utilisateurService` et un timeout de 2 s. S'il ne répond pas : 503 « Vérification impossible, réessayez plus tard ».

Appelé par ms-billetterie-service.

## Configuration
Les propriétés de ce service sont dans `config-repo/ms-evenement-service.properties` (Config Server).
**Pas de survente** : le décrément est fait par une seule requête `UPDATE ... SET placesRestantes = placesRestantes - q WHERE placesRestantes >= q`. Si deux clients réservent les dernières places en même temps, une seule mise à jour réussit.
