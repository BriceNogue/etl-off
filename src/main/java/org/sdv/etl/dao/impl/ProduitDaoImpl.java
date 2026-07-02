package org.sdv.etl.dao.impl;

/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.ProduitDao;
import org.sdv.etl.domain.Produit;
import org.sdv.etl.repository.ProduitRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProduitDaoImpl implements ProduitDao {

    private final ProduitRepository produitRepository;

    @Override
    public List<Produit> saveAll(List<Produit> produits) {
        return produitRepository.saveAll(produits);
    }
}
