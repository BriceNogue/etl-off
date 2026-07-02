package org.sdv.etl.controller;

/**
 * Import
 */

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.sdv.etl.dto.ProduitDto;
import org.sdv.etl.service.ProduitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Tag(name = "Produits", description = "Consultation des produits alimentaires Open Food Facts")
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProduitController {

    private final ProduitService produitService;

    @Operation(summary = "Top produits par marque", description = "Retourne les N produits les plus énergétiques pour une marque donnée.")
    @ApiResponse(responseCode = "200", description = "Liste des produits trouvés")
    @GetMapping("/top-by-brand")
    public ResponseEntity<List<ProduitDto>> getTopByBrand(
            @Parameter(description = "Nom de la marque") @RequestParam String brand,
            @Parameter(description = "Nombre de résultats") @RequestParam int limit) {
        return ResponseEntity.ok(produitService.getTopByBrand(brand, limit));
    }

    @Operation(summary = "Top produits par catégorie")
    @GetMapping("/top-by-category")
    public ResponseEntity<List<ProduitDto>> getTopByCategory(
            @RequestParam String category,
            @RequestParam int limit) {
        return ResponseEntity.ok(produitService.getTopByCategory(category, limit));
    }

    @Operation(summary = "Top produits par marque et catégorie")
    @GetMapping("/top-by-brand-category")
    public ResponseEntity<List<ProduitDto>> getTopByBrandCategory(
            @RequestParam String brand,
            @RequestParam String category,
            @RequestParam int limit) {
        return ResponseEntity.ok(produitService.getTopByBrandAndCategory(brand, category, limit));
    }
}
