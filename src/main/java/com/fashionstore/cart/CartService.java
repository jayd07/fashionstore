package com.fashionstore.cart;

import com.fashionstore.product.Product;
import com.fashionstore.product.ProductRepository;
import com.fashionstore.user.User;
import com.fashionstore.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartResponse addToCart(CartIdentity identity, AddToCartRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!product.isActive()) {
            throw new RuntimeException("Product inactive");
        }

        if (product.getStock() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }

        Optional<CartItem> existing = findExistingCartItem(identity, product);
        CartItem cartItem;

        if (existing.isPresent()) {
            cartItem = existing.get();
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
        } else {
            cartItem = new CartItem();
            applyIdentity(cartItem, identity);
            cartItem.setProduct(product);
            cartItem.setQuantity(request.getQuantity());
        }

        cartRepository.save(cartItem);

        return toResponse(cartItem);
    }

    @Transactional
    public List<CartResponse> getCart(CartIdentity identity) {
        return listItems(identity)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void clearCart(CartIdentity identity) {
        if (identity.isGuest()) {
            cartRepository.deleteByGuestId(identity.guestId());
            return;
        }
        cartRepository.deleteByUserEmail(identity.userEmail());
    }

    @Transactional
    public CartResponse updateQuantity(CartIdentity identity, Long cartItemId, Integer quantity) {
        CartItem cartItem = findCartItem(identity, cartItemId);

        Product product = cartItem.getProduct();
        if (!product.isActive()) {
            throw new RuntimeException("Product inactive");
        }

        if (product.getStock() < quantity) {
            throw new RuntimeException("Requested quantity exceeds stock");
        }

        cartItem.setQuantity(quantity);
        cartRepository.save(cartItem);
        return toResponse(cartItem);
    }

    @Transactional
    public void removeItem(CartIdentity identity, Long cartItemId) {
        CartItem cartItem = findCartItem(identity, cartItemId);
        cartRepository.delete(cartItem);
    }

    private void applyIdentity(CartItem cartItem, CartIdentity identity) {
        if (identity.isGuest()) {
            cartItem.setGuestId(identity.guestId());
            cartItem.setUser(null);
            cartItem.setUserEmail(null);
            return;
        }

        User user = userRepository.findByEmail(identity.userEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        cartItem.setUser(user);
        cartItem.setUserEmail(user.getEmail());
        cartItem.setGuestId(null);
    }

    private Optional<CartItem> findExistingCartItem(CartIdentity identity, Product product) {
        if (identity.isGuest()) {
            return cartRepository.findByGuestIdAndProduct(identity.guestId(), product);
        }

        User user = userRepository.findByEmail(identity.userEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepository.findByUserAndProduct(user, product);
    }

    private List<CartItem> listItems(CartIdentity identity) {
        if (identity.isGuest()) {
            return cartRepository.findByGuestId(identity.guestId());
        }
        userRepository.findByEmail(identity.userEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepository.findByUserEmail(identity.userEmail());
    }

    private CartItem findCartItem(CartIdentity identity, Long cartItemId) {
        if (identity.isGuest()) {
            return cartRepository.findByIdAndGuestId(cartItemId, identity.guestId())
                    .orElseThrow(() -> new RuntimeException("Cart item not found"));
        }

        return cartRepository.findByIdAndUserEmail(cartItemId, identity.userEmail())
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
    }

    private CartResponse toResponse(CartItem cartItem) {
        Product product = cartItem.getProduct();
        return new CartResponse(
                cartItem.getId(),
                product.getId(),
                product.getName(),
                product.getImageUrl(),
                product.getPrice(),
                cartItem.getQuantity()
        );
    }
}
