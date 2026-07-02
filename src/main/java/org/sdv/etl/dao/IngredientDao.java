package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Ingredient;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données de la table {@code ingredient}.
 */
public interface IngredientDao {

    Optional<Ingredient> findByNom(String nom);

    Ingredient save(Ingredient ingredient);

    List<Ingredient> saveAll(List<Ingredient> ingredients);
}
