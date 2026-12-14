package kirill.hits.recipebook.service.util;

import kirill.hits.recipebook.model.DishProduct;
import kirill.hits.recipebook.model.Product;

import java.util.List;

public class NutritionCalculator {

    private static final double NUTRITION_REFERENCE_GRAMS = 100.0;
    private static final double ROUNDING_FACTOR = 100.0;

    public static double calculateCalories( List<DishProduct> items) {
        double total = 0;

        for (DishProduct dp : items) {
            Product p = dp.getProduct();
            total += p.getCalories() * dp.getAmount() / NUTRITION_REFERENCE_GRAMS;
        }

        return round(total);
    }

    public static double calculateProteins(List<DishProduct> items) {
        double total = 0;

        for (DishProduct dp : items) {
            Product p = dp.getProduct();
            total += p.getProteins() * dp.getAmount() / NUTRITION_REFERENCE_GRAMS;
        }

        return round(total);
    }

    public static double calculateFats(List<DishProduct> items) {
        double total = 0;

        for (DishProduct dp : items) {
            Product p = dp.getProduct();
            total += p.getFats() * dp.getAmount() / NUTRITION_REFERENCE_GRAMS;
        }

        return round(total);
    }

    public static double calculateCarbs(List<DishProduct> items) {
        double total = 0;

        for (DishProduct dp : items) {
            Product p = dp.getProduct();
            total += p.getCarbs() * dp.getAmount() / NUTRITION_REFERENCE_GRAMS;
        }

        return round(total);
    }

    private static double round(double value) {
        return Math.round(value * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }
}