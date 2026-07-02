package org.sdv.etl.service;

import org.sdv.etl.dto.ElementStatDto;

import java.util.List;

/**
 * Contrat d'accès aux statistiques d'agrégation sur ingrédients, allergènes et additifs.
 */
public interface StatistiqueService {

    /**
     * @param limit nombre maximal d'éléments retournés
     * @return ingrédients les plus fréquents, triés par nombre d'apparitions décroissant
     */
    List<ElementStatDto> getTopIngredients(int limit);

    /**
     * @param limit nombre maximal d'éléments retournés
     * @return allergènes les plus fréquents
     */
    List<ElementStatDto> getTopAllergenes(int limit);

    /**
     * @param limit nombre maximal d'éléments retournés
     * @return additifs les plus fréquents
     */
    List<ElementStatDto> getTopAdditifs(int limit);
}
