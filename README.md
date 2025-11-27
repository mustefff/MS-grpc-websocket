# MS-grpc-websocket

Projets de microservices bancaires avec gRPC et WebSocket

## Structure du Repository

```
.
├── ms4/    # Service bancaire avec gRPC
└── ms5/    # Service bancaire avec WebSocket
```

## MS4 - Service Bancaire gRPC

Service bancaire utilisant gRPC pour la communication entre microservices.

**Technologies** : Spring Boot, gRPC, Protocol Buffers

**Port** : 9090 (gRPC), 8080 (HTTP)

**Fonctionnalités** :
- Gestion des clients
- Consultation de solde
- Virements
- Paiements
- Historique des transactions (streaming)

[Voir le README de ms4](./ms4/README.md)

## MS5 - Service Bancaire WebSocket

Service bancaire avec notifications en temps réel via WebSocket.

**Technologies** : Spring Boot, WebSocket, REST API

**Port** : 8081

**Fonctionnalités** :
- API REST pour opérations bancaires
- Notifications temps réel via WebSocket
- Gestion des clients
- Virements et paiements

[Voir le README de ms5](./ms5/README.md)

## Démarrage Rapide

### MS4 (gRPC)
```bash
cd ms4
mvn clean install
mvn spring-boot:run
```

### MS5 (WebSocket)
```bash
cd ms5
mvn clean install
mvn spring-boot:run
```

## Auteur

Développé dans le cadre d'un projet d'apprentissage des microservices.
