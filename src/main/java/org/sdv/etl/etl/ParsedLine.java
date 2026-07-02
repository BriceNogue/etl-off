package org.sdv.etl.etl;

import java.util.List;

/**
 * Ligne CSV nettoyée, prête pour la résolution des références en base.
 */
public record ParsedLine(
        String nom,
        String categorie,
        String marque,
        Character scoreNutritionnel,
        Double energie100g,
        Double graisse100g,
        List<String> ingredients,
        List<String> allergenes,
        List<String> additifs
) {
}
