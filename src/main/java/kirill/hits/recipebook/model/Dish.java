package kirill.hits.recipebook.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import kirill.hits.recipebook.model.enums.DishCategory;
import kirill.hits.recipebook.model.enums.Flag;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

@Entity
@Table(name = "dishes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Dish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2)
    private String name;

    @NotNull
    @Min(0)
    private Double calories;

    @NotNull
    @Min(0)
    private Double proteins;

    @NotNull
    @Min(0)
    private Double fats;

    @NotNull
    @Min(0)
    private Double carbs;

    @NotNull
    @Min(1)
    private Double portionSize;

    @Enumerated(EnumType.STRING)
    private DishCategory category;

    @OneToMany(mappedBy = "dish", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<DishProduct> products = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "dish_flags")
    @Enumerated(EnumType.STRING)
    private Set<Flag> flags = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "dish_images")
    @Column(name = "image_path")
    private List<String> images = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    private void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void updateDishFields(Dish dish) {
        this.setName(dish.getName());
        this.setPortionSize(dish.getPortionSize());
        this.setCategory(dish.getCategory());
        this.setFlags(new HashSet<>(dish.getFlags()));

        this.setCalories(dish.getCalories());
        this.setProteins(dish.getProteins());
        this.setFats(dish.getFats());
        this.setCarbs(dish.getCarbs());

        this.setImages(new ArrayList<>(dish.getImages()));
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

    private double roundToTwoDecimalPlaces(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public void fillMissingNutrients(double calories, double proteins, double fats, double carbs) {
        setNutrientIfMissing(this.calories, calories, this::setCalories);
        setNutrientIfMissing(this.proteins, proteins, this::setProteins);
        setNutrientIfMissing(this.fats, fats, this::setFats);
        setNutrientIfMissing(this.carbs, carbs, this::setCarbs);
    }
}