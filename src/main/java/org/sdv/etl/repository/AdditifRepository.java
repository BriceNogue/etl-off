package org.sdv.etl.repository;

import org.sdv.etl.domain.Additif;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AdditifRepository extends JpaRepository<Additif, Long> {
    Optional<Additif> findByNom(String nom);
}
