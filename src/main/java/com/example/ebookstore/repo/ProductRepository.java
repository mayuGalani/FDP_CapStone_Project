package com.example.ebookstore.repo;

import com.example.ebookstore.model.Product;
import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
        select p from Product p
        where (:categoryId is null or p.category.id = :categoryId)
          and (:brandId is null or p.brand.id = :brandId)
        order by p.title
        """)
    List<Product> search(@Param("categoryId") Long categoryId, @Param("brandId") Long brandId);

    List<Product> findTop5ByCategoryIdAndIdNotOrderByTitle(Long categoryId, Long id);

    @Query("""
        select p from Product p
        where p.category.id in :categoryIds and p.id not in :excludeIds
        order by p.title
        """)
    List<Product> findByCategoriesExcluding(@Param("categoryIds") Collection<Long> categoryIds,
                                            @Param("excludeIds") Collection<Long> excludeIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);
}
