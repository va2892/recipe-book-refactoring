package kirill.hits.recipebook.service;

import kirill.hits.recipebook.model.DishProduct;
import kirill.hits.recipebook.model.Product;
import kirill.hits.recipebook.model.enums.CookingType;
import kirill.hits.recipebook.model.enums.ProductCategory;
import kirill.hits.recipebook.repository.DishProductRepository;
import kirill.hits.recipebook.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.Map;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final DishProductRepository dishProductRepository;

    private static final Comparator<Product> DEFAULT_COMPARATOR =
            Comparator.comparing(
                    Product::getName,
                    String.CASE_INSENSITIVE_ORDER
            );

    private static final Map<String, Comparator<Product>> SORT_COMPARATORS =
            Map.of(
                    "calories", Comparator.comparingDouble(Product::getCalories),
                    "proteins", Comparator.comparingDouble(Product::getProteins),
                    "fats", Comparator.comparingDouble(Product::getFats),
                    "carbs", Comparator.comparingDouble(Product::getCarbs)
            );

    public Product create(Product product) throws BadRequestException {
        return productRepository.save(product);
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow( () -> new RuntimeException("Product not found") );
    }


    public Product update(Long id, Product product) {

        Product existing = getById(id);

        existing.setName(product.getName());
        existing.setCalories(product.getCalories());
        existing.setProteins(product.getProteins());
        existing.setFats(product.getFats());
        existing.setCarbs(product.getCarbs());
        existing.setCategory(product.getCategory());
        existing.setCookingType(product.getCookingType());
        existing.setComposition(product.getComposition());
        existing.setFlags(product.getFlags());
        existing.setImages(product.getImages());

        return productRepository.save(existing);
    }

    public void delete(Long id) {

        List<DishProduct> usages = dishProductRepository.findByProductId(id);

        if (!usages.isEmpty()) {

            String dishes = usages.stream()
                    .map(dp -> dp.getDish().getName())
                    .distinct()
                    .reduce((a, b) -> a + ", " + b)
                    .orElse("");

            throw new RuntimeException(
                    "Продукт используется в блюдах: " + dishes
            );
        }

        productRepository.deleteById(id);
    }

    public List<Product> searchByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Product> findFilteredAndSortedProducts(String name, ProductCategory category, CookingType cookingType, Boolean vegan, Boolean glutenFree, Boolean sugarFree, String sortBy, String direction) {
        List<Product> products = productRepository.findAll();

        return products.stream()

                .filter(p ->
                        name == null ||
                                p.getName().toLowerCase()
                                        .contains(name.toLowerCase())
                )

                .filter(p ->
                        category == null ||
                                p.getCategory() == category
                )

                .filter(p ->
                        cookingType == null ||
                                p.getCookingType() == cookingType
                )

                .filter(p ->
                        vegan == null ||
                                p.isVegan() == vegan
                )

                .filter(p ->
                        glutenFree == null ||
                                p.isGlutenFree() == glutenFree
                )

                .filter(p ->
                        sugarFree == null ||
                                p.isSugarFree() == sugarFree
                )

                .sorted((a, b) -> {
                    Comparator<Product> comparator = SORT_COMPARATORS.getOrDefault(sortBy, DEFAULT_COMPARATOR);

                    int cmp = comparator.compare(a, b);

                    return direction.equals("desc") ? -cmp : cmp;
                })

                .toList();
    }
}
