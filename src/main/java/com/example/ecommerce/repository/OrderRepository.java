package com.example.ecommerce.repository;

import com.example.ecommerce.entity.Order; // Corrected: Must import your own entity
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> { // Corrected: Use your Order entity here

    List<Order> findByUserEmail(String userEmail);

}