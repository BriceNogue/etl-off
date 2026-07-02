package org.sdv.etl.repository;

import org.sdv.etl.domain.Allergene;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AllergeneRepository extends JpaRepository<Allergene, Long> {
    Optional<Allergene> findByNom(String nom);
}
