# ms-paiement-service

**Port** : 8084 · **Responsable** : Hadir Ben Salem

Traite les paiements et les remboursements via un prestataire de paiement simulé. Base : `db_paiement`.

## API
| Méthode | URL | Rôle |
|---|---|---|
| POST | /paiements | Payer une réservation : statut PAYE ou REFUSE (201) |
| GET | /paiements/{id} | Détail d'un paiement |
| GET | /paiements?reservationId= | Historique des tentatives d'une réservation |
| POST | /paiements/{id}/remboursement | Rembourser un paiement PAYE |

Modes acceptés : `CARTE`, `E_DINAR`, `PAYPAL`.

## Communication
Aucun appel sortant. Appelé uniquement par ms-billetterie-service (OpenFeign). Service interne : pas de route sur la Gateway.

## Configuration
Les propriétés de ce service sont dans `config-repo/ms-paiement-service.properties` (Config Server).
- `ticketflow.paiement.plafond=2000` : au-delà, le paiement est REFUSE.
- `ticketflow.paiement.delai-ms=0` : temps de réponse simulé. Le passer à 3000 puis faire `POST http://localhost:8084/actuator/refresh` (sans redémarrer, grâce à `@RefreshScope`) pour tester le timeout et le Circuit Breaker de la billetterie.
- **Anti double paiement** : si la réservation a déjà un paiement PAYE, le même paiement est renvoyé, sans nouveau débit.
