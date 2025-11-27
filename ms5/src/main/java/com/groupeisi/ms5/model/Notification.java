package com.groupeisi.ms5.model;

public class Notification {
    private String type;
    private String message;
    private Long numeroTel;
    private double montant;
    private double nouveauSolde;

    public Notification() {}

    public Notification(String type, String message, Long numeroTel, double montant, double nouveauSolde) {
        this.type = type;
        this.message = message;
        this.numeroTel = numeroTel;
        this.montant = montant;
        this.nouveauSolde = nouveauSolde;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Long getNumeroTel() {
        return numeroTel;
    }

    public void setNumeroTel(Long numeroTel) {
        this.numeroTel = numeroTel;
    }

    public double getMontant() {
        return montant;
    }

    public void setMontant(double montant) {
        this.montant = montant;
    }

    public double getNouveauSolde() {
        return nouveauSolde;
    }

    public void setNouveauSolde(double nouveauSolde) {
        this.nouveauSolde = nouveauSolde;
    }
}
