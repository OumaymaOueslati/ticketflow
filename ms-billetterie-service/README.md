# ms-billetterie-service

**Port** : 8083 · **Responsable** : Oumayma Oueslati

Crée et suit les réservations (EN_ATTENTE, CONFIRMEE, ANNULEE, EXPIREE), confirme le paiement et émet les billets avec leur QR code. Base : `db_billetterie`.

## API
| Méthode | URL | Rôle |
|---|---|---|
| POST | /reservations | Réserver des places (EN_ATTENTE, expire après 10 min) |
| GET | /reservations | Mes réservations (toutes pour l'administrateur) |
| GET | /reservations/{id} | Détail |
| POST | /reservations/{id}/paiement | Payer : CONFIRMEE + billet |
| DELETE | /reservations/{id} | Annuler (remboursement si déjà payée, places libérées) |
| GET | /reservations/{id}/billet | Billet avec le QR code en base64 |
| GET | /reservations/{id}/billet/qrcode | Image PNG du QR code |
| GET | /reservations/statistiques | Suivi des ventes (administrateur) |

## Communication
- OpenFeign vers **ms-evenement-service** (vérifier et décrémenter les places) : Circuit Breaker `evenementService`, timeout 2 s, sinon 503.
- OpenFeign vers **ms-paiement-service** (`POST /paiements`) : Circuit Breaker `paiementService`, sinon 503 et la réservation reste EN_ATTENTE.
- **Kafka** : publie `ReservationConfirmee` sur le topic `reservations`, après le commit en base. Une panne de Kafka est seulement journalisée et ne bloque jamais la réservation.

## Configuration
Les propriétés de ce service sont dans `config-repo/ms-billetterie-service.properties` (Config Server).
Un scheduler vérifie toutes les 30 s les réservations EN_ATTENTE dépassées : elles passent EXPIREE et les places sont rendues. Si ms-evenement est en panne à ce moment, la libération est retentée au passage suivant.
