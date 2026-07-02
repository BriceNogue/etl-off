package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Ingrédient composant un produit. Le nom est unique en base après nettoyage des données CSV.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "ingredient", indexes = {@Index(name = "idx_ing_nom", columnList = "nom", unique = true)})
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ingredient")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    public Ingredient(String nom) {
        this.nom = nom;
    }
}
