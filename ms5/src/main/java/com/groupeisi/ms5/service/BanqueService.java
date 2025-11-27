package com.groupeisi.ms5.service;

import com.groupeisi.ms5.handler.BanqueWebSocketHandler;
import com.groupeisi.ms5.model.Client;
import com.groupeisi.ms5.model.Notification;
import com.groupeisi.ms5.model.Transaction;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BanqueService {

    private final Map<Long, Client> clients = new ConcurrentHashMap<>();
    private final BanqueWebSocketHandler webSocketHandler;

    public BanqueService(BanqueWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    public Client ajouterClient(Client client) {
        if (clients.containsKey(client.getNumeroTel())) {
            throw new RuntimeException("Client existe déjà");
        }
        clients.put(client.getNumeroTel(), client);
        
        Notification notification = new Notification(
            "NOUVEAU_CLIENT",
            "Nouveau client ajouté: " + client.getNom() + " " + client.getPrenom(),
            client.getNumeroTel(),
            0,
            client.getSolde()
        );
        webSocketHandler.broadcastNotification(notification);
        
        return client;
    }

    public Client getClient(Long numeroTel) {
        Client client = clients.get(numeroTel);
        if (client == null) {
            throw new RuntimeException("Client non trouvé");
        }
        return client;
    }

    public double getSolde(Long numeroTel) {
        Client client = getClient(numeroTel);
        return client.getSolde();
    }

    public Transaction effectuerVirement(Transaction transaction) {
        Client emetteur = getClient(transaction.getNumeroEmetteur());
        Client destinataire = getClient(transaction.getNumeroDestinataire());

        if (emetteur.getSolde() < transaction.getMontant()) {
            throw new RuntimeException("Solde insuffisant");
        }

        emetteur.setSolde(emetteur.getSolde() - transaction.getMontant());
        destinataire.setSolde(destinataire.getSolde() + transaction.getMontant());

        Notification notifEmetteur = new Notification(
            "VIREMENT_EMIS",
            "Virement de " + transaction.getMontant() + " vers " + transaction.getNumeroDestinataire(),
            emetteur.getNumeroTel(),
            transaction.getMontant(),
            emetteur.getSolde()
        );
        webSocketHandler.sendNotificationToClient(emetteur.getNumeroTel(), notifEmetteur);

        Notification notifDestinataire = new Notification(
            "VIREMENT_RECU",
            "Virement reçu de " + transaction.getMontant() + " de " + transaction.getNumeroEmetteur(),
            destinataire.getNumeroTel(),
            transaction.getMontant(),
            destinataire.getSolde()
        );
        webSocketHandler.sendNotificationToClient(destinataire.getNumeroTel(), notifDestinataire);

        return transaction;
    }

    public Transaction effectuerPaiement(Transaction transaction) {
        Client client = getClient(transaction.getNumeroEmetteur());

        if (client.getSolde() < transaction.getMontant()) {
            throw new RuntimeException("Solde insuffisant");
        }

        client.setSolde(client.getSolde() - transaction.getMontant());

        Notification notification = new Notification(
            "PAIEMENT",
            "Paiement de " + transaction.getMontant() + ": " + transaction.getDescription(),
            client.getNumeroTel(),
            transaction.getMontant(),
            client.getSolde()
        );
        webSocketHandler.sendNotificationToClient(client.getNumeroTel(), notification);

        return transaction;
    }

    public Map<Long, Client> getAllClients() {
        return clients;
    }
}
