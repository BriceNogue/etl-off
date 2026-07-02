package org.sdv.etl.dao.impl;
/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.AdditifDao;
import org.sdv.etl.domain.Additif;
import org.sdv.etl.repository.AdditifRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class AdditifDaoImpl implements AdditifDao {

    private final AdditifRepository additifRepository;

    @Override
    public Optional<Additif> findByNom(String nom) {
        return additifRepository.findByNom(nom);
    }

    @Override
    public Additif save(Additif additif) {
        return additifRepository.save(additif);
    }

    @Override
    public List<Additif> saveAll(List<Additif> additifs) {
        return additifRepository.saveAll(additifs);
    }
}
