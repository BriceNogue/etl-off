package org.sdv.etl.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Additif alimentaire (ex. {@code E500 - Carbonates de sodium}). Le nom est unique en base.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "additif", indexes = {@Index(name = "idx_add_nom", columnList = "nom", unique = true)})
public class Additif {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_additif")
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    public Additif(String nom) {
        this.nom = nom;
    }
}
