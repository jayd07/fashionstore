package com.fashionstore.wishlist;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public List<WishlistResponse> list() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return wishlistService.list(email);
    }

    @PostMapping
    public ResponseEntity<WishlistResponse> add(@Valid @RequestBody WishlistRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.add(email, request.getProductId()));
    }

    @DeleteMapping("/{wishlistItemId}")
    public ResponseEntity<Void> remove(@PathVariable Long wishlistItemId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        wishlistService.remove(email, wishlistItemId);
        return ResponseEntity.noContent().build();
    }
}
