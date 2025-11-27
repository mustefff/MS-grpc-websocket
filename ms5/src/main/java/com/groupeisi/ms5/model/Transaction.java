package com.groupeisi.ms5.model;

public class Transaction {
    private String type;
    private Long numeroEmetteur;
    private Long numeroDestinataire;
    private double montant;
    private String description;

    public Transaction() {}

    public Transaction(String type, Long numeroEmetteur, Long numeroDestinataire, double montant, String description) {
        this.type = type;
        this.numeroEmetteur = numeroEmetteur;
        this.numeroDestinataire = numeroDestinataire;
        this.montant = montant;
        this.description = description;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getNumeroEmetteur() {
        return numeroEmetteur;
    }

    public void setNumeroEmetteur(Long numeroEmetteur) {
        this.numeroEmetteur = numeroEmetteur;
    }

    public Long getNumeroDestinataire() {
        return numeroDestinataire;
    }

    public void setNumeroDestinataire(Long numeroDestinataire) {
        this.numeroDestinataire = numeroDestinataire;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
