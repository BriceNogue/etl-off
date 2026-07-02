package org.sdv.etl.etl;

import org.sdv.etl.domain.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * Transforme une ligne CSV en données nettoyées puis en entité {@link Produit}.
 */
@Component
public class LineProcessor {

    /**
     * Phase 1 — Parse et nettoie une ligne sans accès base de données.
     */
    public ParsedLine parse(String line) {
        if (line == null || line.isBlank()) {
            return null;
        }

        String[] columns = line.split("\\|", -1);
        if (columns.length <= CsvColumns.INGREDIENTS) {
            return null;
        }

        String cleanNom = DataCleaner.cleanText(columns[CsvColumns.NOM]);
        if (cleanNom.isEmpty()) {
            return null;
        }

        Character score = null;
        String rawScore = columns[CsvColumns.SCORE_NUTRITIONNEL];
        if (!rawScore.isBlank()) {
            score = rawScore.trim().toUpperCase().charAt(0);
        }

        Double graisse = columns.length > CsvColumns.GRAISSE_100G
                ? DataCleaner.parseDouble(columns[CsvColumns.GRAISSE_100G])
                : 0.0;

        List<String> allergenes = columns.length > CsvColumns.ALLERGENES
                ? DataCleaner.splitAndCleanIngredients(columns[CsvColumns.ALLERGENES])
                : List.of();

        List<String> additifs = columns.length > CsvColumns.ADDITIFS
                ? DataCleaner.splitAndCleanAdditives(columns[CsvColumns.ADDITIFS])
                : List.of();

        return new ParsedLine(
                cleanNom,
                DataCleaner.cleanText(columns[CsvColumns.CATEGORIE]),
                DataCleaner.cleanText(columns[CsvColumns.MARQUE]),
                score,
                DataCleaner.parseDouble(columns[CsvColumns.ENERGIE_100G]),
                graisse,
                DataCleaner.splitAndCleanIngredients(columns[CsvColumns.INGREDIENTS]),
                allergenes,
                additifs
        );
    }

    /**
     * Phase 3 — Assemble un produit à partir des caches déjà chargés (sans requête SQL).
     */
    public Produit toProduit(ParsedLine parsed,
                             Map<String, Categorie> categories,
                             Map<String, Marque> marques,
                             Map<String, Ingredient> ingredients,
                             Map<String, Allergene> allergenes,
                             Map<String, Additif> additifs) {
        Produit produit = new Produit();
        produit.setNom(parsed.nom());
        produit.setScoreNutritionnel(parsed.scoreNutritionnel());
        produit.setEnergie100g(parsed.energie100g());
        produit.setGraisse100g(parsed.graisse100g());

        if (!parsed.categorie().isEmpty()) {
            produit.setCategorie(categories.get(parsed.categorie()));
        }
        if (!parsed.marque().isEmpty()) {
            produit.setMarque(marques.get(parsed.marque()));
        }

        for (String nom : parsed.ingredients()) {
            Ingredient ingredient = ingredients.get(nom);
            if (ingredient != null) {
                produit.getIngredients().add(ingredient);
            }
        }
        for (String nom : parsed.allergenes()) {
            Allergene allergene = allergenes.get(nom);
            if (allergene != null) {
                produit.getAllergenes().add(allergene);
            }
        }
        for (String nom : parsed.additifs()) {
            Additif additif = additifs.get(nom);
            if (additif != null) {
                produit.getAdditifs().add(additif);
            }
        }

        return produit;
    }
}
