package org.sdv.etl.dto;


public record ProduitDto(Long id, String nom, Character scoreNutritionnel, Double energie100g, Double graisse100g, String category, String brand) {}
