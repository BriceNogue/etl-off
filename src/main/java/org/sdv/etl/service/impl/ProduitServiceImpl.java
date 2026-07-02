package org.sdv.etl.service.impl;

import lombok.RequiredArgsConstructor;
import org.sdv.etl.dto.ProduitDto;
import org.sdv.etl.domain.Produit;
import org.sdv.etl.repository.ProduitRepository;
import org.sdv.etl.service.ProduitService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProduitServiceImpl implements ProduitService {

    private final ProduitRepository produitRepository;

    @Override
    @Cacheable(value = "products", key = "'brand-' + #brand + '-' + #limit")
    public List<ProduitDto> getTopByBrand(String brand, int limit) {
        return produitRepository.findTopByBrand(brand.toLowerCase().trim(), PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    @Cacheable(value = "products", key = "'category-' + #category + '-' + #limit")
    public List<ProduitDto> getTopByCategory(String category, int limit) {
        return produitRepository.findTopByCategory(category.toLowerCase().trim(), PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    @Override
    @Cacheable(value = "products", key = "'brand-cat-' + #brand + '-' + #category + '-' + #limit")
    public List<ProduitDto> getTopByBrandAndCategory(String brand, String category, int limit) {
        return produitRepository.findTopByBrandAndCategory(
                        brand.toLowerCase().trim(), category.toLowerCase().trim(), PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    private ProduitDto toDto(Produit p) {
        String nomCategorie = p.getCategorie() != null ? p.getCategorie().getNom() : "Inconnue";
        String nomMarque = p.getMarque() != null ? p.getMarque().getNom() : "Inconnue";
        return new ProduitDto(
                p.getId(),
                p.getNom(),
                p.getScoreNutritionnel(),
                p.getEnergie100g(),
                p.getGraisse100g() != null ? p.getGraisse100g() : 0.0,
                nomCategorie,
                nomMarque
        );
    }
}
