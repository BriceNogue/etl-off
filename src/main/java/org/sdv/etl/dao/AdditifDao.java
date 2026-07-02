package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Additif;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données de la table {@code additif}.
 */
public interface AdditifDao {

    Optional<Additif> findByNom(String nom);

    Additif save(Additif additif);

    List<Additif> saveAll(List<Additif> additifs);
}
