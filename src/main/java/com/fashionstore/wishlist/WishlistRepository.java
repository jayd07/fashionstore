package com.fashionstore.wishlist;

import com.fashionstore.product.Product;
import com.fashionstore.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUserEmailOrderByIdDesc(String userEmail);
    Optional<WishlistItem> findByIdAndUserEmail(Long id, String userEmail);
    Optional<WishlistItem> findByUserAndProduct(User user, Product product);
}
