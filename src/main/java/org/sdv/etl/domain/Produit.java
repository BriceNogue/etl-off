package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Produit alimentaire issu de la base Open Food Facts.
 * <p>
 * Règles métier :
 * <ul>
 *   <li>appartient à exactement une {@link Categorie} et une {@link Marque}</li>
 *   <li>le score nutritionnel (Nutri-Score) va de {@code A} (excellent) à {@code F} (mauvais)</li>
 *   <li>les ingrédients, allergènes et additifs sont des associations N-N uniques en base</li>
 * </ul>
 */
@Entity
@Table(name = "produit")
@Getter
@Setter
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produit")
    private Long id;

    @Column(nullable = false, length = 255)
    private String nom;

    @Column(name = "score_nutritionnel", length = 1)
    private Character scoreNutritionnel;

    @Column(name = "energie_100g")
    private Double energie100g;

    @Column(name = "graisse_100g")
    private Double graisse100g;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categorie")
    private Categorie categorie;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_marque")
    private Marque marque;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "produit_ingredient",
            joinColumns = @JoinColumn(name = "id_produit"),
            inverseJoinColumns = @JoinColumn(name = "id_ingredient")
    )
    private Set<Ingredient> ingredients = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "produit_additif",
            joinColumns = @JoinColumn(name = "id_produit"),
            inverseJoinColumns = @JoinColumn(name = "id_additif")
    )
    private Set<Additif> additifs = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "produit_allergene",
            joinColumns = @JoinColumn(name = "id_produit"),
            inverseJoinColumns = @JoinColumn(name = "id_allergene")
    )
    private Set<Allergene> allergenes = new HashSet<>();
}
