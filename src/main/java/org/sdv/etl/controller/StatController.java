package org.sdv.etl.controller;

/**
 * Import
 */

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.sdv.etl.dto.ElementStatDto;
import org.sdv.etl.service.StatistiqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Tag(name = "Statistiques", description = "Agrégations sur ingrédients, allergènes et additifs")
@RestController
@RequiredArgsConstructor
public class StatController {

    private final StatistiqueService statistiqueService;

    @Operation(summary = "Ingrédients les plus courants")
    @GetMapping("/ingredients/top")
    public ResponseEntity<List<ElementStatDto>> getTopIngredients(@RequestParam int limit) {
        return ResponseEntity.ok(statistiqueService.getTopIngredients(limit));
    }

    @Operation(summary = "Allergènes les plus fréquents")
    @GetMapping("/allergens/top")
    public ResponseEntity<List<ElementStatDto>> getTopAllergenes(@RequestParam int limit) {
        return ResponseEntity.ok(statistiqueService.getTopAllergenes(limit));
    }

    @Operation(summary = "Additifs les plus récurrents")
    @GetMapping("/additives/top")
    public ResponseEntity<List<ElementStatDto>> getTopAdditifs(@RequestParam int limit) {
        return ResponseEntity.ok(statistiqueService.getTopAdditifs(limit));
    }
}
