package com.example.pricing.adapter.out.fixtures;

import com.example.pricing.adapter.out.persistence.jpa.PriceEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public final class PriceEntityMother {

    private PriceEntityMother() {
    }

    public static Builder builder() {
        return new Builder()
                .withId(1L)
                .withProductId(35455)
                .withBrandId(1)
                .withRateId(1)
                .withStartDate(OffsetDateTime.parse("2020-06-14T00:00:00Z"))
                .withEndDate(OffsetDateTime.parse("2020-12-31T23:59:59Z"))
                .withPriority(0)
                .withPrice(new BigDecimal("35.50"))
                .withCurrency("EUR");
    }

    public static List<PriceEntity> zaraPricingCase() {
        return List.of(
                builder()
                        .withId(1L)
                        .withRateId(1)
                        .withProductId(35455)
                        .withStartDate(OffsetDateTime.parse("2020-06-14T00:00:00Z"))
                        .withEndDate(OffsetDateTime.parse("2020-12-31T23:59:59Z"))
                        .withPriority(0)
                        .withPrice(new BigDecimal("35.50"))
                        .build(),
                builder()
                        .withId(2L)
                        .withRateId(2)
                        .withProductId(35455)
                        .withStartDate(OffsetDateTime.parse("2020-06-14T15:00:00Z"))
                        .withEndDate(OffsetDateTime.parse("2020-06-14T18:30:00Z"))
                        .withPriority(1)
                        .withPrice(new BigDecimal("25.45"))
                        .build(),
                builder()
                        .withId(3L)
                        .withRateId(3)
                        .withProductId(35455)
                        .withStartDate(OffsetDateTime.parse("2020-06-15T00:00:00Z"))
                        .withEndDate(OffsetDateTime.parse("2020-06-15T11:00:00Z"))
                        .withPriority(1)
                        .withPrice(new BigDecimal("30.50"))
                        .build(),
                builder()
                        .withId(4L)
                        .withRateId(4)
                        .withProductId(35455)
                        .withStartDate(OffsetDateTime.parse("2020-06-15T16:00:00Z"))
                        .withEndDate(OffsetDateTime.parse("2020-12-31T23:59:59Z"))
                        .withPriority(1)
                        .withPrice(new BigDecimal("38.95"))
                        .build()
        );
    }

    public static final class Builder {
        private final PriceEntity entity = new PriceEntity();

        public Builder withId(Long id) {
            entity.setId(id);
            return this;
        }

        public Builder withProductId(Integer productId) {
            entity.setProductId(productId);
            return this;
        }

        public Builder withBrandId(Integer brandId) {
            entity.setBrandId(brandId);
            return this;
        }

        public Builder withRateId(Integer rateId) {
            entity.setRateId(rateId);
            return this;
        }

        public Builder withStartDate(OffsetDateTime startDate) {
            entity.setStartDate(startDate);
            return this;
        }

        public Builder withEndDate(OffsetDateTime endDate) {
            entity.setEndDate(endDate);
            return this;
        }

        public Builder withPriority(Integer priority) {
            entity.setPriority(priority);
            return this;
        }

        public Builder withPrice(BigDecimal price) {
            entity.setPrice(price);
            return this;
        }

        public Builder withCurrency(String currency) {
            entity.setCurrency(currency);
            return this;
        }

        public PriceEntity build() {
            return entity;
        }
    }
}
