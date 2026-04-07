package com.fashionstore.wishlist;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class WishlistResponse {
    private Long id;
    private Long productId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String description;
    private String category;
}
