package com.example.ecommerce.service;

import com.example.ecommerce.dto.Cart;
import com.example.ecommerce.dto.CartItem;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public Order placeOrder(Cart cart, String userEmail) {
        Order order = new Order();
        order.setUserEmail(userEmail);
        order.setOrderDate(LocalDateTime.now());
        order.setTotalAmount(cart.getTotal());

        for (CartItem item : cart.getItems().values()) {
            Product dbProduct = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProduct().getName()));

            if (dbProduct.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + dbProduct.getName());
            }

            dbProduct.setStock(dbProduct.getStock() - item.getQuantity());
            productRepository.save(dbProduct);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(dbProduct);
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPrice(dbProduct.getPrice());
            orderItem.setOrder(order);
            order.getItems().add(orderItem);
        }

        return orderRepository.save(order);
    }
}