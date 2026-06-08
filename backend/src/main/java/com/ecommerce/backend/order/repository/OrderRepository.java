package com.ecommerce.backend.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.ecommerce.backend.order.entity.OrderEntity;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

}
