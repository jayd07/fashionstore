package com.fashionstore.cart;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class CartResponse {
    Long id;
    Long productId;
    String name;
    String imageUrl;
    BigDecimal price;
    Integer quantity;
}
