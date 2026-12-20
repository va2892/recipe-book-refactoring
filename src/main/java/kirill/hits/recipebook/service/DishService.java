package kirill.hits.recipebook.service;

import kirill.hits.recipebook.model.Dish;
import kirill.hits.recipebook.model.DishProduct;
import kirill.hits.recipebook.model.Product;
import kirill.hits.recipebook.model.enums.DishCategory;
import kirill.hits.recipebook.model.enums.Flag;
import kirill.hits.recipebook.repository.DishRepository;
import kirill.hits.recipebook.repository.ProductRepository;
import kirill.hits.recipebook.service.util.FlagValidator;
import kirill.hits.recipebook.service.util.MacroParser;
import kirill.hits.recipebook.service.util.NutritionCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
public class DishService {

    private final DishRepository dishRepository;
    private final ProductRepository productRepository;

    private double roundToTwoDecimalPlaces(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public Dish create(Dish dish) {
        prepareDishForSaving(dish);
        return dishRepository.save(dish);
    }

    public List<Dish> getAll() {
        return dishRepository.findAll();
    }

    public Dish getById(Long id) {
        return dishRepository.findById(id).orElseThrow( () -> new RuntimeException("Dish not found") );
    }

    private void updateDishFields(Dish existing, Dish dish) {
        existing.setName(dish.getName());
        existing.setPortionSize(dish.getPortionSize());
        existing.setCategory(dish.getCategory());
        existing.setFlags(new HashSet<>(dish.getFlags()));

        existing.setCalories(dish.getCalories());
        existing.setProteins(dish.getProteins());
        existing.setFats(dish.getFats());
        existing.setCarbs(dish.getCarbs());

        existing.setImages(new ArrayList<>(dish.getImages()));
    }

    private void updateDishProducts(Dish existing, Dish dish) {
        existing.getProducts().clear();

        if (dish.getProducts() != null) {
            for (DishProduct dp : dish.getProducts()) {
                Product product = productRepository
                        .findById(dp.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                DishProduct newDp = new DishProduct();
                newDp.setProduct(product);
                newDp.setAmount(dp.getAmount());
                newDp.setDish(existing);

                existing.getProducts().add(newDp);
            }
        }
    }

    public Dish update(Long id, Dish dish) {
        Dish existing = getById(id);

        updateDishFields(existing, dish);
        updateDishProducts(existing, dish);
        prepareDishForSaving(existing);

        return dishRepository.save(existing);
    }

    public void delete(Long id) {
        dishRepository.deleteById(id);
    }

    private void setNutrientIfMissing(
            Double currentValue,
            double calculatedValue,
            Consumer<Double> setter
    ) {
        if (currentValue == null || currentValue == 0) {
                setter.accept(roundToTwoDecimalPlaces(calculatedValue));
        }
    }

    private void prepareDishNameAndCategory(Dish dish) {
        DishCategory macroCategory = MacroParser.parseCategory(dish.getName());

        if (dish.getCategory() == null && macroCategory != null) {
            dish.setCategory(macroCategory);
        }

        dish.setName(MacroParser.cleanName(dish.getName()));
    }

    private void resolveDishProducts(Dish dish) {
        if (dish.getProducts() != null) {
            for (DishProduct dp : dish.getProducts()) {
                Product fullProduct = productRepository
                        .findById(dp.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                dp.setProduct(fullProduct);
                dp.setDish(dish);
            }
        }
    }

    private void fillMissingNutrients(Dish dish) {
        double calories = NutritionCalculator.calculateCalories(dish.getProducts());
        double proteins = NutritionCalculator.calculateProteins(dish.getProducts());
        double fats = NutritionCalculator.calculateFats(dish.getProducts());
        double carbs = NutritionCalculator.calculateCarbs(dish.getProducts());

        setNutrientIfMissing(dish.getCalories(), calories, dish::setCalories);
        setNutrientIfMissing(dish.getProteins(), proteins, dish::setProteins);
        setNutrientIfMissing(dish.getFats(), fats, dish::setFats);
        setNutrientIfMissing(dish.getCarbs(), carbs, dish::setCarbs);
    }

    private void filterDishFlags(Dish dish) {
        Set<Flag> allowedFlags = FlagValidator.calculateAllowedFlags(dish.getProducts());
        dish.getFlags().retainAll(allowedFlags);
    }

    private void prepareDishForSaving(Dish dish) {
        prepareDishNameAndCategory(dish);
        resolveDishProducts(dish);
        fillMissingNutrients(dish);
        filterDishFlags(dish);
    }

    public double calculateCalories(Dish dish) {

        if (dish.getProducts() == null || dish.getProducts().isEmpty()) {
            return 0;
        }

        return dish.getProducts().stream()
                .mapToDouble(dp ->
                        dp.getProduct().getCalories() *
                                dp.getAmount() / 100.0
                )
                .sum();
    }

    public List<Dish> filter(DishCategory category,
                             String name,
                             Boolean vegan,
                             Boolean glutenFree,
                             Boolean sugarFree) {

        return dishRepository.filter(category, name, vegan, glutenFree, sugarFree);
    }

    private double totalCalories(Dish dish) {
        if (dish.getProducts() == null || dish.getProducts().isEmpty()) {
            return 0;
        }

        return dish.getProducts().stream()
                .mapToDouble(dp ->
                        dp.getProduct().getCalories() * dp.getAmount() / 100.0
                )
                .sum();
    }
}