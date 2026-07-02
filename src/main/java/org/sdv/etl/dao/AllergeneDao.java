package org.sdv.etl.dao;

/**
 * Import
 */

import org.sdv.etl.domain.Allergene;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux données de la table {@code allergene}.
 */
public interface AllergeneDao {

    Optional<Allergene> findByNom(String nom);

    Allergene save(Allergene allergene);

    List<Allergene> saveAll(List<Allergene> allergenes);
}
