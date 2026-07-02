package org.sdv.etl.dao.impl;

/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.IngredientDao;
import org.sdv.etl.domain.Ingredient;
import org.sdv.etl.repository.IngredientRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IngredientDaoImpl implements IngredientDao {

    private final IngredientRepository ingredientRepository;

    @Override
    public Optional<Ingredient> findByNom(String nom) {
        return ingredientRepository.findByNom(nom);
    }

    @Override
    public Ingredient save(Ingredient ingredient) {
        return ingredientRepository.save(ingredient);
    }

    @Override
    public List<Ingredient> saveAll(List<Ingredient> ingredients) {
        return ingredientRepository.saveAll(ingredients);
    }
}
