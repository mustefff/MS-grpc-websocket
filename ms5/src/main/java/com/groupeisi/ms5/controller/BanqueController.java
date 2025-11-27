package com.groupeisi.ms5.controller;

import com.groupeisi.ms5.model.Client;
import com.groupeisi.ms5.model.Transaction;
import com.groupeisi.ms5.service.BanqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/banque")
public class BanqueController {

    private final BanqueService banqueService;

    public BanqueController(BanqueService banqueService) {
        this.banqueService = banqueService;
    }

    @GetMapping("/")
    public ResponseEntity<Map<String, String>> home() {
        return ResponseEntity.ok(Map.of("message", "Service bancaire WebSocket"));
    }

    @PostMapping("/clients")
    public ResponseEntity<Client> ajouterClient(@RequestBody Client client) {
        try {
            Client nouveauClient = banqueService.ajouterClient(client);
            return ResponseEntity.ok(nouveauClient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/clients/{numeroTel}")
    public ResponseEntity<Client> getClient(@PathVariable Long numeroTel) {
        try {
            Client client = banqueService.getClient(numeroTel);
            return ResponseEntity.ok(client);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/clients")
    public ResponseEntity<Map<Long, Client>> getAllClients() {
        return ResponseEntity.ok(banqueService.getAllClients());
    }

    @GetMapping("/solde/{numeroTel}")
    public ResponseEntity<Map<String, Double>> getSolde(@PathVariable Long numeroTel) {
        try {
            double solde = banqueService.getSolde(numeroTel);
            return ResponseEntity.ok(Map.of("solde", solde));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/virement")
    public ResponseEntity<Transaction> effectuerVirement(@RequestBody Transaction transaction) {
        try {
            transaction.setType("VIREMENT");
            Transaction result = banqueService.effectuerVirement(transaction);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/paiement")
    public ResponseEntity<Transaction> effectuerPaiement(@RequestBody Transaction transaction) {
        try {
            transaction.setType("PAIEMENT");
            Transaction result = banqueService.effectuerPaiement(transaction);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
