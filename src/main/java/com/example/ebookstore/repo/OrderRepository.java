package com.example.ebookstore.repo;

import com.example.ebookstore.model.*;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<CustomerOrder> findByIdAndUserId(Long id, Long userId);

    /** Distinct products the user bought in non-cancelled orders, most recent first. */
    @Query("""
        select oi.product from OrderItem oi
        where oi.order.user.id = :userId and oi.order.status = com.example.ebookstore.model.OrderStatus.CONFIRMED
        group by oi.product
        order by max(oi.order.createdAt) desc
        """)
    List<Product> findPurchasedProducts(@Param("userId") Long userId);
}
