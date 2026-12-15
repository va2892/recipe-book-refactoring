package kirill.hits.recipebook.service.util;

import kirill.hits.recipebook.model.DishProduct;
import kirill.hits.recipebook.model.Product;

import java.util.List;
import java.util.function.ToDoubleFunction;

public class NutritionCalculator {

    private static final double NUTRITION_REFERENCE_GRAMS = 100.0;
    private static final double ROUNDING_FACTOR = 100.0;

    private static double calculateTotal(
            List<DishProduct> items,
            ToDoubleFunction<Product> nutrientExtractor
    ) {
        double total = 0;

        for (DishProduct dp : items) {
            Product p = dp.getProduct();
            total += nutrientExtractor.applyAsDouble(p) * dp.getAmount() / NUTRITION_REFERENCE_GRAMS;
        }

        return round(total);
    }

    public static double calculateCalories(List<DishProduct> items) {
        return calculateTotal(items, Product::getCalories);
    }

    public static double calculateProteins(List<DishProduct> items) {
        return calculateTotal(items, Product::getProteins);
    }

    public static double calculateFats(List<DishProduct> items) {
        return calculateTotal(items, Product::getFats);
    }

    public static double calculateCarbs(List<DishProduct> items) {
        return calculateTotal(items, Product::getCarbs);
    }

    private static double round(double value) {
        return Math.round(value * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }
}