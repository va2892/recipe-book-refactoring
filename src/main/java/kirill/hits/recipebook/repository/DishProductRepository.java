package kirill.hits.recipebook.repository;

import kirill.hits.recipebook.model.DishProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DishProductRepository extends JpaRepository<DishProduct, Long> {

    @Query("""
        SELECT CASE WHEN COUNT(dp) > 0 THEN true ELSE false END
        FROM DishProduct dp
        WHERE dp.product.id = ?1
        """)
    boolean existsByProductId(Long productId);

    @Query("SELECT dp FROM DishProduct dp WHERE dp.product.id = ?1")
    List<DishProduct> findByProductId(Long productId);

}