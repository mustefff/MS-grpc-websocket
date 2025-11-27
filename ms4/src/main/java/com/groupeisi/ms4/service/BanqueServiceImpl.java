package com.groupeisi.ms4.service;

import com.groupeisi.ms4.grpc.*;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@GrpcService
public class BanqueServiceImpl extends BanqueServiceGrpc.BanqueServiceImplBase {

    /
    private final Map<Long, ClientInfo> clients = new ConcurrentHashMap<>();
    
    // Stockage de l'historique des transactions
    private final Map<Long, List<TransactionEvent>> transactionHistory = new ConcurrentHashMap<>();

   

    @Override
    public void addClient(AddClientRequest request, StreamObserver<ClientResponse> responseObserver) {
        try {
            ClientInfo client = ClientInfo.newBuilder()
                    .setNumeroTel(request.getNumeroTel())
                    .setSolde(request.getSolde())
                    .setNom(request.getNom())
                    .setPrenom(request.getPrenom())
                    .build();

            if (clients.containsKey(request.getNumeroTel())) {
                responseObserver.onError(
                    Status.ALREADY_EXISTS
                        .withDescription("Un client avec ce numéro de téléphone existe déjà")
                        .asRuntimeException()
                );
                return;
            }

            clients.put(request.getNumeroTel(), client);
            
            transactionHistory.put(request.getNumeroTel(), new ArrayList<>());

            ClientResponse response = ClientResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Client ajouté avec succès")
                    .setClient(client)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void getSolde(GetSoldeRequest request, StreamObserver<SoldeResponse> responseObserver) {
        try {
            ClientInfo client = clients.get(request.getNumeroTel());

            if (client == null) {
                responseObserver.onError(
                    Status.NOT_FOUND
                        .withDescription("Client non trouvé avec le numéro: " + request.getNumeroTel())
                        .asRuntimeException()
                );
                return;
            }

            SoldeResponse response = SoldeResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Solde récupéré avec succès")
                    .setSolde(client.getSolde())
                    .setNumeroTel(client.getNumeroTel())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void addTransfer(AddTransferRequest request, StreamObserver<TransferResponse> responseObserver) {
        try {
            ClientInfo emetteur = clients.get(request.getNumeroEmetteur());
            ClientInfo destinataire = clients.get(request.getNumeroDestinataire());

            // Vérifications
            if (emetteur == null) {
                responseObserver.onError(
                    Status.NOT_FOUND
                        .withDescription("Client émetteur non trouvé avec le numéro: " + request.getNumeroEmetteur())
                        .asRuntimeException()
                );
                return;
            }

            if (destinataire == null) {
                responseObserver.onError(
                    Status.NOT_FOUND
                        .withDescription("Client destinataire non trouvé avec le numéro: " + request.getNumeroDestinataire())
                        .asRuntimeException()
                );
                return;
            }

            if (emetteur.getSolde() < request.getMontant()) {
                responseObserver.onError(
                    Status.FAILED_PRECONDITION
                        .withDescription("Solde insuffisant. Solde actuel: " + emetteur.getSolde() + ", Montant demandé: " + request.getMontant())
                        .asRuntimeException()
                );
                return;
            }

            // Effectuer le virement
            ClientInfo newEmetteur = emetteur.toBuilder()
                    .setSolde(emetteur.getSolde() - request.getMontant())
                    .build();

            ClientInfo newDestinataire = destinataire.toBuilder()
                    .setSolde(destinataire.getSolde() + request.getMontant())
                    .build();

            clients.put(request.getNumeroEmetteur(), newEmetteur);
            clients.put(request.getNumeroDestinataire(), newDestinataire);

            String date = LocalDateTime.now().format(formatter);

            // Ajouter à l'historique
            addToHistory(request.getNumeroEmetteur(), "VIREMENT_SORTANT", -request.getMontant(), 
                        request.getDescription(), newEmetteur.getSolde());
            addToHistory(request.getNumeroDestinataire(), "VIREMENT_ENTRANT", request.getMontant(), 
                        request.getDescription(), newDestinataire.getSolde());

            TransferInfo transferInfo = TransferInfo.newBuilder()
                    .setNumeroEmetteur(request.getNumeroEmetteur())
                    .setNumeroDestinataire(request.getNumeroDestinataire())
                    .setMontant(request.getMontant())
                    .setDescription(request.getDescription())
                    .setDate(date)
                    .build();

            TransferResponse response = TransferResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Virement effectué avec succès")
                    .setTransfer(transferInfo)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
    public void addPayment(AddPaymentRequest request, StreamObserver<PaymentResponse> responseObserver) {
        try {
            ClientInfo client = clients.get(request.getNumeroTel());

            if (client == null) {
                responseObserver.onError(
                    Status.NOT_FOUND
                        .withDescription("Client non trouvé avec le numéro: " + request.getNumeroTel())
                        .asRuntimeException()
                );
                return;
            }

            if (client.getSolde() < request.getMontant()) {
                responseObserver.onError(
                    Status.FAILED_PRECONDITION
                        .withDescription("Solde insuffisant. Solde actuel: " + client.getSolde() + ", Montant demandé: " + request.getMontant())
                        .asRuntimeException()
                );
                return;
            }

            // Effectuer le paiement
            ClientInfo newClient = client.toBuilder()
                    .setSolde(client.getSolde() - request.getMontant())
                    .build();

            clients.put(request.getNumeroTel(), newClient);

            String date = LocalDateTime.now().format(formatter);

            // Ajouter à l'historique
            addToHistory(request.getNumeroTel(), "PAIEMENT", -request.getMontant(), 
                        request.getDescription(), newClient.getSolde());

            PaymentInfo paymentInfo = PaymentInfo.newBuilder()
                    .setNumeroTel(request.getNumeroTel())
                    .setMontant(request.getMontant())
                    .setDescription(request.getDescription())
                    .setDate(date)
                    .build();

            PaymentResponse response = PaymentResponse.newBuilder()
                    .setStatus("SUCCESS")
                    .setMessage("Paiement effectué avec succès")
                    .setPayment(paymentInfo)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }

    @Override
public void getTransactionHistory(GetHistoryRequest request, StreamObserver<TransactionEvent> responseObserver) {
    try {
        // Récupérer l'historique du client
        List<TransactionEvent> history = transactionHistory.get(request.getNumeroTel());

        // Si pas d'historique, on termine
        if (history == null || history.isEmpty()) {
            responseObserver.onCompleted();
            return;
        }

        // Envoyer toutes les transactions d'un coup
        for (TransactionEvent event : history) {
            responseObserver.onNext(event);
        }

        // Terminer le stream
        responseObserver.onCompleted();

    } catch (Exception e) {
        responseObserver.onError(Status.INTERNAL
            .withDescription("Erreur lors de la récupération de l'historique")
            .withCause(e)
            .asRuntimeException());
    }
}

    // Méthode utilitaire pour ajouter une transaction à l'historique
    private void addToHistory(Long numeroTel, String type, double montant, String description, double nouveauSolde) {
    // Créer un événement sans date
    TransactionEvent event = TransactionEvent.newBuilder()
            .setType(type)
            .setMontant(montant)
            .setDescription(description)
            .setNouveauSolde(nouveauSolde)
            .build();

    // Ajouter à l'historique
    if (!transactionHistory.containsKey(numeroTel)) {
        transactionHistory.put(numeroTel, new ArrayList<>());
    }
    transactionHistory.get(numeroTel).add(event);
}
}
