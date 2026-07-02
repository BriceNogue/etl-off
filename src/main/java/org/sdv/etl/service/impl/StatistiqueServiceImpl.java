package org.sdv.etl.service.impl;

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dto.ElementStatDto;
import org.sdv.etl.repository.ProduitRepository;
import org.sdv.etl.service.StatistiqueService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements StatistiqueService {

    private final ProduitRepository produitRepository;

    @Override
    @Cacheable(value = "stats", key = "'ingredients-' + #limit")
    public List<ElementStatDto> getTopIngredients(int limit) {
        return produitRepository.findTopIngredients(PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    @Cacheable(value = "stats", key = "'allergenes-' + #limit")
    public List<ElementStatDto> getTopAllergenes(int limit) {
        return produitRepository.findTopAllergenes(PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    @Cacheable(value = "stats", key = "'additifs-' + #limit")
    public List<ElementStatDto> getTopAdditifs(int limit) {
        return produitRepository.findTopAdditifs(PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    private ElementStatDto toDto(Object[] row) {
        return new ElementStatDto((String) row[0], (Long) row[1]);
    }
}
