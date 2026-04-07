package com.fashionstore.order;

import com.fashionstore.cart.CartItem;
import com.fashionstore.cart.CartRepository;
import com.fashionstore.product.Product;
import com.fashionstore.product.ProductRepository;
import com.fashionstore.user.User;
import com.fashionstore.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderResponse create(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<CartItem> cartItems = cartRepository.findByUserEmail(userEmail);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cartItems) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));
            if (!product.isActive()) {
                throw new RuntimeException("Product inactive");
            }
            if (product.getStock() < item.getQuantity()) {
                throw new RuntimeException("Insufficient stock");
            }
            BigDecimal itemTotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
            product.setStock(product.getStock() - item.getQuantity());
        }
        OrderEntity order = new OrderEntity();
        order.setUserEmail(userEmail);
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);
        order.setTotalAmount(total);
        orderRepository.save(order);
        cartRepository.deleteByUserEmail(userEmail);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> history(String userEmail) {
        userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private OrderResponse toResponse(OrderEntity order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .status(order.getStatus().name())
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
