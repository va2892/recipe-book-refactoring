package kirill.hits.recipebook.service.util;

import kirill.hits.recipebook.model.DishProduct;
import kirill.hits.recipebook.model.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("NutritionCalculator: расчет нутриентов")
public class NutritionCalculatorTest {

    private DishProduct createDishProduct(Product p, double amount) {
        DishProduct d = new DishProduct();
        d.setProduct(p);
        d.setAmount(amount);
        return d;
    }

    private Product createProduct(double calories, double proteins, double fats, double carbs) {
        return Product.builder()
                .name("Test")
                .calories(calories)
                .proteins(proteins)
                .fats(fats)
                .carbs(carbs)
                .build();
    }

    @Test
    @DisplayName("Корректный расчет калорий нескольких ингредиентов")
    void shouldCalculateCaloriesCorrectly() {
        Product p1 = createProduct(100, 0, 0, 0);
        Product p2 = createProduct(200, 0, 0, 0);

        List<DishProduct> items = List.of(
                createDishProduct(p1, 100),
                createDishProduct(p2, 50)
        );

        assertEquals(200, NutritionCalculator.calculateCalories(items), 0.001);
    }

    @Test
    @DisplayName("Корректный расчет белков нескольких ингредиентов")
    void shouldCalculateProteinsCorrectly() {
        Product p1 = createProduct(0, 10, 0, 0);
        Product p2 = createProduct(0, 20, 0, 0);

        List<DishProduct> items = List.of(
                createDishProduct(p1, 100),
                createDishProduct(p2, 50)
        );

        assertEquals(20, NutritionCalculator.calculateProteins(items), 0.001);
    }

    @Test
    @DisplayName("Корректный расчет жиров нескольких ингредиентов")
    void shouldCalculateFatsCorrectly() {
        Product p1 = createProduct(0, 0, 10, 0);
        Product p2 = createProduct(0, 0, 20, 0);

        List<DishProduct> items = List.of(
                createDishProduct(p1, 100),
                createDishProduct(p2, 50)
        );

        assertEquals(20, NutritionCalculator.calculateFats(items), 0.001);
    }

    @Test
    @DisplayName("Корректный расчет углеводов нескольких ингредиентов")
    void shouldCalculateCarbsCorrectly() {
        Product p1 = createProduct(0, 0, 0, 10);
        Product p2 = createProduct(0, 0, 0, 20);

        List<DishProduct> items = List.of(
                createDishProduct(p1, 100),
                createDishProduct(p2, 50)
        );

        assertEquals(20, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Расчет различных нутриентов нескольких продуктов")
    void shouldCalculateMixedNutrientsCorrectly() {
        Product p1 = createProduct(100, 10, 5, 20);
        Product p2 = createProduct(240, 14, 8, 30);

        List<DishProduct> items = List.of(
                createDishProduct(p1, 100),
                createDishProduct(p2, 50)
        );

        assertEquals(220, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(17, NutritionCalculator.calculateProteins(items), 0.001);
        assertEquals(9, NutritionCalculator.calculateFats(items), 0.001);
        assertEquals(35, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Расчет КБЖУ при большом количестве ингредиентов")
    void shouldHandleLargeAmountOfIngredients() {
        Product p = createProduct(100, 10, 5, 20);

        List<DishProduct> items = new ArrayList<>();

        for (int i = 0; i < 100; i++) {
            items.add(createDishProduct(p, 50));
        }

        assertEquals(5000, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(500, NutritionCalculator.calculateProteins(items), 0.001);
        assertEquals(250, NutritionCalculator.calculateFats(items), 0.001);
        assertEquals(1000, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Проверка граничных значений округления")
    void shouldRoundBoundaryValuesCorrectly() {
        Product p1 = createProduct(1.124, 0, 0, 0);
        Product p2 = createProduct(1.125, 0, 0, 0);
        Product p3 = createProduct(1.126, 0, 0, 0);

        assertEquals(1.12, NutritionCalculator.calculateCalories(List.of(createDishProduct(p1, 100))), 0.001);
        assertEquals(1.13, NutritionCalculator.calculateCalories(List.of(createDishProduct(p2, 100))), 0.001);
        assertEquals(1.13, NutritionCalculator.calculateCalories(List.of(createDishProduct(p3, 100))), 0.001);
    }

    @Test
    @DisplayName("Округление выполняется после суммирования")
    void shouldRoundAfterSummation() {
        Product p = createProduct(1.125, 0, 0, 0);

        List<DishProduct> items = List.of(
                createDishProduct(p, 100),
                createDishProduct(p, 100)
        );

        assertEquals(2.25, NutritionCalculator.calculateCalories(items), 0.001);
    }

    @Test
    @DisplayName("Нулевое КБЖУ при пустом списке ингредиентов")
    void shouldReturnZeroForEmptyList() {
        List<DishProduct> items = List.of();

        assertEquals(0, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateProteins(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateFats(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Нулевое КБЖУ при ингредиенте с нулевой массой")
    void shouldReturnZeroForZeroMassIngredient() {
        Product p = createProduct(100, 10, 10, 10);

        List<DishProduct> items = List.of(
                createDishProduct(p, 0)
        );

        assertEquals(0, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateProteins(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateFats(items), 0.001);
        assertEquals(0, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Округление дробных маленьких значений КБЖУ")
    void shouldHandleSmallValues() {
        Product p = createProduct(115, 15, 15, 15);

        List<DishProduct> items = List.of(
                createDishProduct(p, 3.3)
        );

        assertEquals(3.80, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(0.50, NutritionCalculator.calculateProteins(items), 0.001);
        assertEquals(0.50, NutritionCalculator.calculateFats(items), 0.001);
        assertEquals(0.50, NutritionCalculator.calculateCarbs(items), 0.001);
    }

    @Test
    @DisplayName("Корректный расчет КБЖУ при большой массе ингредиента")
    void shouldHandleLargeValues() {
        Product p = createProduct(115, 15, 15, 15);

        List<DishProduct> items = List.of(
                createDishProduct(p, 1000)
        );

        assertEquals(1150, NutritionCalculator.calculateCalories(items), 0.001);
        assertEquals(150, NutritionCalculator.calculateProteins(items), 0.01);
        assertEquals(150, NutritionCalculator.calculateFats(items), 0.01);
        assertEquals(150, NutritionCalculator.calculateCarbs(items), 0.01);
    }
}
