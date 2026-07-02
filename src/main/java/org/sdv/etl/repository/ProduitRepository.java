package org.sdv.etl.repository;

import org.sdv.etl.domain.Produit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {

    @Query("SELECT p FROM Produit p WHERE LOWER(p.marque.nom) = LOWER(:brand) ORDER BY p.energie100g DESC NULLS LAST")
    List<Produit> findTopByBrand(@Param("brand") String brand, Pageable pageable);

    @Query("SELECT p FROM Produit p WHERE LOWER(p.categorie.nom) = LOWER(:category) ORDER BY p.energie100g DESC NULLS LAST")
    List<Produit> findTopByCategory(@Param("category") String category, Pageable pageable);

    @Query("SELECT p FROM Produit p WHERE LOWER(p.marque.nom) = LOWER(:brand) AND LOWER(p.categorie.nom) = LOWER(:category) ORDER BY p.energie100g DESC NULLS LAST")
    List<Produit> findTopByBrandAndCategory(@Param("brand") String brand, @Param("category") String category, Pageable pageable);

    /**
     * Agrège le nombre de produits par ingrédient, trié par fréquence décroissante.
     */
    @Query("SELECT i.nom, COUNT(p.id) FROM Produit p JOIN p.ingredients i GROUP BY i.nom ORDER BY COUNT(p.id) DESC")
    List<Object[]> findTopIngredients(Pageable pageable);

    /**
     * Agrège le nombre de produits par allergène, trié par fréquence décroissante.
     */
    @Query("SELECT a.nom, COUNT(p.id) FROM Produit p JOIN p.allergenes a GROUP BY a.nom ORDER BY COUNT(p.id) DESC")
    List<Object[]> findTopAllergenes(Pageable pageable);

    /**
     * Agrège le nombre de produits par additif, trié par fréquence décroissante.
     */
    @Query("SELECT ad.nom, COUNT(p.id) FROM Produit p JOIN p.additifs ad GROUP BY ad.nom ORDER BY COUNT(p.id) DESC")
    List<Object[]> findTopAdditifs(Pageable pageable);
}
