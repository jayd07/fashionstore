package com.fashionstore.order;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByUserEmail(String userEmail);
    List<OrderEntity> findByUserEmailOrderByCreatedAtDesc(String userEmail);
}
