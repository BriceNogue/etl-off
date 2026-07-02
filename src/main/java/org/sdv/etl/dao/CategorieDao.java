package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Categorie;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données de la table {@code categorie}.
 */
public interface CategorieDao {

    Optional<Categorie> findByNom(String nom);

    Categorie save(Categorie categorie);

    List<Categorie> saveAll(List<Categorie> categories);
}
