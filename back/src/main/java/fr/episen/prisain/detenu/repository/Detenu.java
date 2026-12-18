package fr.episen.prisain.detenu.repository;

import fr.episen.prisain.carte.repository.Cellule;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Detenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String prenom;

    @Column(name = "numero_ecrou")
    private String numeroEcrou;

    /** Cellule d'affectation (US1 · carte) : vide tant que le détenu n'est affecté nulle part. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cellule_id")
    private Cellule cellule;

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

    public Cellule getCellule() {
        return cellule;
    }

    public void affecter(Cellule cellule) {
        this.cellule = cellule;
    }
}
