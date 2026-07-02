package org.sdv.etl.etl;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Nettoyage et normalisation des données brutes extraites du CSV Open Food Facts.
 * <p>
 * Règles métier appliquées aux listes (ingrédients, allergènes, additifs) :
 * <ul>
 *   <li>suppression des caractères parasites ({@code *}, {@code _})</li>
 *   <li>suppression des pourcentages ({@code 50%})</li>
 *   <li>suppression du contenu entre parenthèses</li>
 *   <li>séparation par virgule, point-virgule ou tiret (hors codes additifs {@code E500 - ...})</li>
 *   <li>rejet des éléments de liste dépassant 255 caractères (limite MLD)</li>
 * </ul>
 */
public final class DataCleaner {

    /** Limite alignée sur le MLD ({@code VARCHAR(255)}). */
    public static final int MAX_NAME_LENGTH = 255;

    private static final Pattern MULTI_SPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern PARENTHESIS_PATTERN = Pattern.compile("\\([^)]*\\)");
    private static final Pattern PERCENTAGE_PATTERN = Pattern.compile("\\d+\\s*%");
    private static final Pattern ADDITIVE_CODE_PATTERN = Pattern.compile("(?i)^\\s*E\\d+.*");

    private DataCleaner() {
    }

    /**
     * Nettoie un texte simple (catégorie, marque, nom de produit).
     *
     * @param text texte brut ; {@code null} accepté
     * @return texte normalisé, ou chaîne vide si absent ou invalide
     */
    public static String cleanText(String text) {
        return truncate(normalizeText(text));
    }

    /**
     * Nettoie un élément de liste (ingrédient, allergène ou additif) selon les règles du TP.
     *
     * @param text élément brut après découpage
     * @return élément nettoyé, ou chaîne vide si absent ou invalide
     */
    public static String cleanListElement(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }

        String cleaned = text.trim();

        while (PARENTHESIS_PATTERN.matcher(cleaned).find()) {
            cleaned = PARENTHESIS_PATTERN.matcher(cleaned).replaceAll("");
        }

        cleaned = PERCENTAGE_PATTERN.matcher(cleaned).replaceAll("");
        cleaned = cleaned.replace("*", "").replace("_", "");

        return normalizeText(cleaned);
    }

    private static String normalizeText(String text) {
        if (text == null) {
            return "";
        }

        String cleaned = text.trim();
        if (cleaned.isEmpty() || cleaned.equalsIgnoreCase("null") || cleaned.equals("-")) {
            return "";
        }

        cleaned = MULTI_SPACE_PATTERN.matcher(cleaned).replaceAll(" ");

        if (cleaned.startsWith("\"") && cleaned.endsWith("\"")) {
            cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
        }

        return cleaned;
    }

    /**
     * Découpe et nettoie une liste d'ingrédients ou d'allergènes.
     * Gère les séparateurs virgule, point-virgule et tiret.
     */
    public static List<String> splitAndCleanIngredients(String raw) {
        return splitAndClean(raw, true);
    }

    /**
     * Découpe et nettoie une liste d'additifs (séparateur virgule uniquement,
     * le tiret faisant partie du libellé {@code E500 - Description}).
     */
    public static List<String> splitAndCleanAdditives(String raw) {
        return splitAndClean(raw, false);
    }

    private static List<String> splitAndClean(String raw, boolean allowDashSeparator) {
        List<String> results = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return results;
        }

        for (String token : raw.split("[,;]")) {
            if (allowDashSeparator && !ADDITIVE_CODE_PATTERN.matcher(token).matches()) {
                for (String part : token.split("\\s+-\\s+")) {
                    addIfValid(results, part);
                }
            } else {
                addIfValid(results, token);
            }
        }
        return results;
    }

    private static void addIfValid(List<String> results, String token) {
        String cleaned = cleanListElement(token);
        if (!cleaned.isEmpty() && cleaned.length() <= MAX_NAME_LENGTH) {
            results.add(cleaned);
        }
    }

    private static String truncate(String text) {
        if (text.length() <= MAX_NAME_LENGTH) {
            return text;
        }
        return text.substring(0, MAX_NAME_LENGTH).trim();
    }

    /**
     * Parse un champ numérique du CSV ; retourne {@code 0.0} si absent ou invalide.
     */
    public static double parseDouble(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
