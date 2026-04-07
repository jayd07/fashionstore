package com.fashionstore.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    private CartIdentity resolveIdentity(String guestIdHeader) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName());

        if (authenticated) {
            return new CartIdentity(authentication.getName(), null);
        }

        if (guestIdHeader == null || guestIdHeader.isBlank()) {
            throw new RuntimeException("Guest cart id missing");
        }

        return new CartIdentity(null, guestIdHeader);
    }

    @GetMapping
    public List<CartResponse> getCart(@RequestHeader(value = "X-Guest-Id", required = false) String guestId) {
        return cartService.getCart(resolveIdentity(guestId));
    }

    @PostMapping
    public ResponseEntity<CartResponse> add(
            @RequestBody AddToCartRequest item,
            @RequestHeader(value = "X-Guest-Id", required = false) String guestId
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(cartService.addToCart(resolveIdentity(guestId), item));
    }

    @DeleteMapping
    public ResponseEntity<Void> clear(@RequestHeader(value = "X-Guest-Id", required = false) String guestId) {
        cartService.clearCart(resolveIdentity(guestId));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartResponse> updateQuantity(
            @PathVariable Long cartItemId,
            @RequestBody UpdateCartItemRequest request,
            @RequestHeader(value = "X-Guest-Id", required = false) String guestId
    ) {
        return ResponseEntity.ok(cartService.updateQuantity(resolveIdentity(guestId), cartItemId, request.getQuantity()));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> removeItem(
            @PathVariable Long cartItemId,
            @RequestHeader(value = "X-Guest-Id", required = false) String guestId
    ) {
        cartService.removeItem(resolveIdentity(guestId), cartItemId);
        return ResponseEntity.noContent().build();
    }
}
