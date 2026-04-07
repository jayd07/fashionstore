package com.fashionstore.cart;

import com.fashionstore.product.Product;
import com.fashionstore.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserEmail(String userEmail);
    void deleteByUserEmail(String userEmail);
    Optional<CartItem> findByIdAndUserEmail(Long id, String userEmail);
    List<CartItem> findByGuestId(String guestId);
    void deleteByGuestId(String guestId);
    Optional<CartItem> findByIdAndGuestId(Long id, String guestId);
    Optional<CartItem> findByGuestIdAndProduct(String guestId, Product product);

    Optional<CartItem> findByUserAndProduct(User user, Product product);
}
