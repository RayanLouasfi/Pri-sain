package fr.episen.prisain.detenu.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Detenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String prenom;

    @Column(name = "numero_ecrou")
    private String numeroEcrou;

    protected Detenu() {
    }

    public Detenu(String nom, String prenom, String numeroEcrou) {
        this.nom = nom;
        this.prenom = prenom;
        this.numeroEcrou = numeroEcrou;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNumeroEcrou() {
        return numeroEcrou;
    }
}
