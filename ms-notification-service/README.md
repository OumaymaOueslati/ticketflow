# ms-notification-service

**Port** : 8085 · **Responsable** : Hadir Ben Salem

Envoie par e-mail la confirmation et le billet après chaque réservation confirmée. L'envoi est simulé dans la console. Base : `db_notification`.

## API
| Méthode | URL | Rôle |
|---|---|---|
| GET | /notifications/{id} | Détail d'une notification |
| GET | /notifications?reservationId= | Notification d'une réservation (sans paramètre : toutes) |
| POST | /notifications/{id}/renvoi | Renvoyer le billet |

## Communication
Aucun appel synchrone. Consomme l'événement Kafka `ReservationConfirmee` (topic `reservations`, groupe `ms-notification-service`) : communication **asynchrone**.

## Configuration
Les propriétés de ce service sont dans `config-repo/ms-notification-service.properties` (Config Server).
- **Pas de doublon** : si Kafka livre deux fois le même message, une seule notification est créée (`reservationId` unique).
- **Erreurs** : 3 nouvelles tentatives espacées d'1 s, puis le message est journalisé et ignoré. Un échec d'envoi est enregistré avec le statut ECHEC, sans jamais impacter la réservation.
- Si ce service est arrêté, Kafka garde les messages et les livre au redémarrage.
