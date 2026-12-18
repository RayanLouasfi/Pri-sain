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
public class Cellule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "zone_id")
    private Zone zone;

    private String numero;

    /** Coordonnées sur le plan de l'étage : elles placent le marqueur des détenus affectés à la cellule. */
    @Column(name = "position_x")
    private double positionX;

    @Column(name = "position_y")
    private double positionY;

    protected Cellule() {
    }

    public Cellule(Zone zone, String numero, double positionX, double positionY) {
        this.zone = zone;
        this.numero = numero;
        this.positionX = positionX;
        this.positionY = positionY;
    }

    public Long getId() {
        return id;
    }

    public Zone getZone() {
        return zone;
    }

    public String getNumero() {
        return numero;
    }

    public double getPositionX() {
        return positionX;
    }

    public double getPositionY() {
        return positionY;
    }
}
