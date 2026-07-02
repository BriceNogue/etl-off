package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Marque;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données de la table {@code marque}.
 */
public interface MarqueDao {

    Optional<Marque> findByNom(String nom);

    Marque save(Marque marque);

    List<Marque> saveAll(List<Marque> marques);
}
