package com.groupeisi.ms5.model;

public class Client {
    private Long numeroTel;
    private String nom;
    private String prenom;
    private double solde;

    public Client() {}

    public Client(Long numeroTel, String nom, String prenom, double solde) {
        this.numeroTel = numeroTel;
        this.nom = nom;
        this.prenom = prenom;
        this.solde = solde;
    }

    public Long getNumeroTel() {
        return numeroTel;
    }

    public void setNumeroTel(Long numeroTel) {
        this.numeroTel = numeroTel;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public double getSolde() {
        return solde;
    }

    public void setSolde(double solde) {
        this.solde = solde;
    }
}
