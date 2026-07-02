package org.sdv.etl.dao.impl;

/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.AllergeneDao;
import org.sdv.etl.domain.Allergene;
import org.sdv.etl.repository.AllergeneRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AllergeneDaoImpl implements AllergeneDao {

    private final AllergeneRepository allergeneRepository;

    @Override
    public Optional<Allergene> findByNom(String nom) {
        return allergeneRepository.findByNom(nom);
    }

    @Override
    public Allergene save(Allergene allergene) {
        return allergeneRepository.save(allergene);
    }

    @Override
    public List<Allergene> saveAll(List<Allergene> allergenes) {
        return allergeneRepository.saveAll(allergenes);
    }
}
