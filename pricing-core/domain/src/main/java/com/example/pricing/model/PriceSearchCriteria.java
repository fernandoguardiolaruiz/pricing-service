package com.example.pricing.model;

import java.time.OffsetDateTime;
import java.util.Objects;

public record PriceSearchCriteria(Integer productId, Integer brandId, OffsetDateTime applicationDate) {

    public PriceSearchCriteria {
        Objects.requireNonNull(productId);
        Objects.requireNonNull(brandId);
        Objects.requireNonNull(applicationDate);
    }

}
