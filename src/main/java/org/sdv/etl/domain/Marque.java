package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Marque commerciale d'un produit. Le nom est unique en base de données.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "marque", indexes = {@Index(name = "idx_mar_nom", columnList = "nom", unique = true)})
public class Marque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_marque")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    public Marque(String nom) {
        this.nom = nom;
    }
}
