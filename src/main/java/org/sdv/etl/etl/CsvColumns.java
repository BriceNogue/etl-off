package org.sdv.etl.etl;

/**
 * Index des colonnes du fichier Open Food Facts (séparateur {@code |}).
 * <p>
 * Le fichier contient 13 432 produits français avec 30 champs par ligne.
 */
public final class CsvColumns {

    public static final int CATEGORIE = 0;
    public static final int MARQUE = 1;
    public static final int NOM = 2;
    public static final int SCORE_NUTRITIONNEL = 3;
    public static final int INGREDIENTS = 4;
    public static final int ENERGIE_100G = 5;
    public static final int GRAISSE_100G = 6;
    public static final int ALLERGENES = 28;
    public static final int ADDITIFS = 29;

    private CsvColumns() {
    }
}
