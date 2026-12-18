package fr.episen.prisain.carte.repository;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Zone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etage_id")
    private Etage etage;

    private String nom;

    private String type;

    protected Zone() {
    }

    public Zone(Etage etage, String nom, String type) {
        this.etage = etage;
        this.nom = nom;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public Etage getEtage() {
        return etage;
    }

    public String getNom() {
        return nom;
    }

    public String getType() {
        return type;
    }
}
