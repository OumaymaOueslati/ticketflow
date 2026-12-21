# eureka-server

**Port** : 8761

Annuaire des services (`@EnableEurekaServer`). Tous les services s'y enregistrent avec leur nom.
La Gateway (`lb://`) et OpenFeign les retrouvent par ce nom, jamais par leur adresse IP.

Tableau de bord : http://localhost:8761
