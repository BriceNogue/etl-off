package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Allergène déclaré pour un produit. Le nom est unique en base de données.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "allergene", indexes = {@Index(name = "idx_all_nom", columnList = "nom", unique = true)})
public class Allergene {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_allergene")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    public Allergene(String nom) {
        this.nom = nom;
    }
}
