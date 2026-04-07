package com.fashionstore.product;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductRequest {

    @NotBlank
    private String name;

    @Positive
    private BigDecimal price;

    @Positive
    private Integer stock;

    private Boolean active;

    private String imageUrl;

    private String description;

    private String category;
}
