package org.sdv.etl.service;

import org.sdv.etl.dto.ProduitDto;

import java.util.List;

/**
 * Contrat d'accès aux produits alimentaires exposés par l'API REST.
 * <p>
 * Les résultats sont triés par énergie pour 100 g décroissante (produits les plus énergétiques en premier).
 */
public interface ProduitService {

    /**
     * @param brand  nom de marque (insensible à la casse)
     * @param limit  nombre maximal de produits retournés
     * @return top N produits pour la marque donnée
     */
    List<ProduitDto> getTopByBrand(String brand, int limit);

    /**
     * @param category nom de catégorie (insensible à la casse)
     * @param limit    nombre maximal de produits retournés
     * @return top N produits pour la catégorie donnée
     */
    List<ProduitDto> getTopByCategory(String category, int limit);

    /**
     * @param brand    nom de marque
     * @param category nom de catégorie
     * @param limit    nombre maximal de produits retournés
     * @return top N produits pour la combinaison marque + catégorie
     */
    List<ProduitDto> getTopByBrandAndCategory(String brand, String category, int limit);
}
