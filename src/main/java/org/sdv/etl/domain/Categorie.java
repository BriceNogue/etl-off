package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Catégorie de produit alimentaire. Le nom est unique en base de données.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "categorie", indexes = {@Index(name = "idx_cat_nom", columnList = "nom", unique = true)})
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categorie")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    public Categorie(String nom) {
        this.nom = nom;
    }
}
