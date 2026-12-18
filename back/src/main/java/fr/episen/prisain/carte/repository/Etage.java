package fr.episen.prisain.carte.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Etage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "batiment_id")
    private Batiment batiment;

    private int numero;

    @Column(name = "plan_url")
    private String planUrl;

    protected Etage() {
    }

    public Etage(Batiment batiment, int numero, String planUrl) {
        this.batiment = batiment;
        this.numero = numero;
        this.planUrl = planUrl;
    }

    public Long getId() {
        return id;
    }

    public Batiment getBatiment() {
        return batiment;
    }

    public int getNumero() {
        return numero;
    }

    public String getPlanUrl() {
        return planUrl;
    }
}
