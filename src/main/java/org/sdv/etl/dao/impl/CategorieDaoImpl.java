package org.sdv.etl.dao.impl;

/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.CategorieDao;
import org.sdv.etl.domain.Categorie;
import org.sdv.etl.repository.CategorieRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CategorieDaoImpl implements CategorieDao {

    private final CategorieRepository categorieRepository;

    @Override
    public Optional<Categorie> findByNom(String nom) {
        return categorieRepository.findByNom(nom);
    }

    @Override
    public Categorie save(Categorie categorie) {
        return categorieRepository.save(categorie);
    }

    @Override
    public List<Categorie> saveAll(List<Categorie> categories) {
        return categorieRepository.saveAll(categories);
    }
}
