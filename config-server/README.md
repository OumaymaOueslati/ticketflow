# config-server

**Port** : 9999

Configuration centralisée de TicketFlow (`@EnableConfigServer`). Il lit le dossier `config-repo` (mode `native`).

- `config-repo/application.properties` : propriétés communes (Eureka, actuator, JWT, Kafka)
- `config-repo/application-docker.properties` : adresses dans le réseau Docker
- `config-repo/<nom-du-service>.properties` : propriétés propres à chaque service

Vérifier : http://localhost:9999/ms-paiement-service/default
