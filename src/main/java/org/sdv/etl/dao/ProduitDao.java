package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Produit;

import java.util.List;

/**
 * Accès aux données de la table {@code produit} et de ses associations.
 */
public interface ProduitDao {

    List<Produit> saveAll(List<Produit> produits);
}
