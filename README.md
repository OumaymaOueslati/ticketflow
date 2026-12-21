# TicketFlow : plateforme de billetterie en microservices

Projet Architecture Logicielle et Microservices, ING4B, SESAME University.
Équipe : Oumayma Oueslati, Nouha Fahem, Hadir Ben Salem.

TicketFlow permet de consulter des concerts et des matchs, de réserver des places sans survente,
de payer en ligne et de recevoir son billet avec un QR code.

**Technologies** : Java 17, Spring Boot 3.5.6, Spring Cloud 2025.0.0 (Config Server, Eureka, Gateway, OpenFeign),
Resilience4j, Kafka, JWT, H2, Docker Compose, Zipkin.

## Architecture

```
                    Clients (web, mobile) ── JWT
                              │
                      API Gateway :8080
       /api/auth · /api/utilisateurs · /api/evenements · /api/reservations
                              │
  ms-utilisateur :8081 ◄─Feign── ms-evenement :8082 ◄─Feign── ms-billetterie :8083 ─Feign─► ms-paiement :8084
                                                                     │
                                                    Kafka (topic reservations)
                                                                     │
                                                           ms-notification :8085

  Eureka :8761 (tous les services s'y enregistrent)   Config Server :9999 (dossier config-repo)
```

Chaque microservice a sa propre base H2 (`db_utilisateur`, `db_evenement`, `db_billetterie`, `db_paiement`, `db_notification`).

## Les dossiers

| Dossier | Port | Rôle | Responsable |
|---|---|---|---|
| `config-server` | 9999 | Configuration centralisée (lit `config-repo`) | Oumayma |
| `config-repo` | | Fichiers de configuration de tous les services | Oumayma |
| `eureka-server` | 8761 | Annuaire des services | Oumayma |
| `gateway` | 8080 | Point d'entrée unique, vérification du JWT | Oumayma |
| `ms-utilisateur-service` | 8081 | Comptes, inscription, connexion, JWT | Nouha |
| `ms-evenement-service` | 8082 | Catalogue, catégories de places, places restantes | Nouha |
| `ms-billetterie-service` | 8083 | Réservations, billets, QR code, publication Kafka | Oumayma |
| `ms-paiement-service` | 8084 | Paiements et remboursements (prestataire simulé) | Hadir |
| `ms-notification-service` | 8085 | E-mail de confirmation (consommateur Kafka) | Hadir |

Chaque dossier a son propre `README.md`, `pom.xml` et `Dockerfile`.

## Lancer le projet

### Option 1 : tout avec Docker (une seule commande)
```
docker compose up --build
```
Le premier lancement prend quelques minutes (téléchargement de Maven et des images).
Vérifier ensuite http://localhost:8761 : les 6 services doivent être **UP**.

### Option 2 : dans IntelliJ (pour développer)
1. Démarrer Kafka et Zipkin : `docker compose up -d kafka zipkin`
2. Lancer dans cet ordre : `ConfigServerApplication`, `EurekaServerApplication`, puis les 5 microservices, puis `GatewayApplication`.

Sans Kafka, tout fonctionne sauf l'envoi des notifications (la réservation n'est jamais bloquée).

## Comptes de test

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | admin@ticketflow.tn | admin123 |
| Organisateur | organisateur@ticketflow.tn | orga123 |
| Client | client@ticketflow.tn | client123 |

## Tester

Ouvrir `requests.http` dans IntelliJ et exécuter les requêtes dans l'ordre : le scénario couvre la connexion,
la création d'un événement, la réservation, le paiement, le billet, l'annulation et les statistiques.
Les tokens sont enregistrés automatiquement entre les requêtes.

Événements de démonstration : 1 = Concert (VIP id 1, Standard id 2), 2 = Derby (Tribune id 3 avec **2 places**, Virage id 4).

## Vérifier les exigences non fonctionnelles

| Exigence | Comment la tester |
|---|---|
| ms-evenement en panne → 503 en 2 s | Arrêter ms-evenement, réserver : réponse 503 « Service indisponible, réessayez plus tard », aucune réservation créée |
| ms-paiement indisponible → réservation conservée 10 min | Dans `config-repo/ms-paiement-service.properties`, mettre `ticketflow.paiement.delai-ms=3000`, puis `POST http://localhost:8084/actuator/refresh`. Le paiement répond 503 et la réservation reste EN_ATTENTE. Après 10 min, elle passe EXPIREE et les places sont rendues |
| Panne de ms-notification sans impact | Arrêter ms-notification, payer : 200 CONFIRMEE. Au redémarrage, Kafka lui livre le message et l'e-mail part |
| Aucune survente | Réserver 3 places en Tribune (2 places) : 409. Le décrément est fait par une seule requête `UPDATE ... WHERE placesRestantes >= quantite` |
| JWT à la Gateway | Requête sans token : 401. Client qui crée un événement : 403 |
| Catalogue disponible si le paiement est en panne | Arrêter ms-paiement : `GET /api/evenements` répond toujours |
| Config externalisée | Timeouts, délai d'expiration, seuils, topic Kafka et secret JWT sont dans `config-repo` |
| Observabilité | `/actuator/metrics/ticketflow.reservations`, `ticketflow.paiements`, `/actuator/prometheus`, traces dans Zipkin (http://localhost:9411, profil docker) |

Pour la démo de l'expiration, on peut mettre `ticketflow.reservation.delai-expiration-minutes=1` dans `config-repo/ms-billetterie-service.properties`.

## Organisation Git

Un dépôt commun avec une branche par microservice (`ms-paiement`, `ms-notification`, ...).
Chacun travaille dans son dossier, puis Oumayma intègre dans `main` après revue des contrats d'API.
