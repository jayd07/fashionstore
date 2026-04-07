package com.fashionstore.wishlist;

import com.fashionstore.product.Product;
import com.fashionstore.product.ProductRepository;
import com.fashionstore.user.User;
import com.fashionstore.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<WishlistResponse> list(String email) {
        userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return wishlistRepository.findByUserEmailOrderByIdDesc(email)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public WishlistResponse add(String email, Long productId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive()) {
            throw new RuntimeException("Product inactive");
        }

        return wishlistRepository.findByUserAndProduct(user, product)
                .map(this::toResponse)
                .orElseGet(() -> {
                    WishlistItem item = new WishlistItem();
                    item.setUser(user);
                    item.setProduct(product);
                    wishlistRepository.save(item);
                    return toResponse(item);
                });
    }

    @Transactional
    public void remove(String email, Long wishlistItemId) {
        WishlistItem item = wishlistRepository.findByIdAndUserEmail(wishlistItemId, email)
                .orElseThrow(() -> new RuntimeException("Wishlist item not found"));
        wishlistRepository.delete(item);
    }

    private WishlistResponse toResponse(WishlistItem item) {
        Product product = item.getProduct();
        return new WishlistResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getImageUrl(),
                product.getDescription(),
                product.getCategory()
        );
    }
}
