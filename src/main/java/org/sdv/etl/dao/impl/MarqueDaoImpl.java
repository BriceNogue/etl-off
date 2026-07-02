package org.sdv.etl.dao.impl;

/**
 * Import
 */

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dao.MarqueDao;
import org.sdv.etl.domain.Marque;
import org.sdv.etl.repository.MarqueRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MarqueDaoImpl implements MarqueDao {

    private final MarqueRepository marqueRepository;

    @Override
    public Optional<Marque> findByNom(String nom) {
        return marqueRepository.findByNom(nom);
    }

    @Override
    public Marque save(Marque marque) {
        return marqueRepository.save(marque);
    }

    @Override
    public List<Marque> saveAll(List<Marque> marques) {
        return marqueRepository.saveAll(marques);
    }
}
