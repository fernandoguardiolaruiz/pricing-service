package com.example.pricing.adapter.out.persistence.jpa;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
public class PriceRepositoryTest {

    @Autowired
    private PriceRepository priceRepository;

    @Test
    @DisplayName("Should return candidate prices for product, brand and application date")
    void givenParameter_WhenFindByParameters_ThenReturnExpectedResult() {
        OffsetDateTime applicationDate = OffsetDateTime.parse("2020-06-14T16:00:00Z");

        List<PriceEntity> result =
                priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        35455,
                        1,
                        applicationDate,
                        applicationDate
                );

        assertThat(result).isNotEmpty();
        assertThat(result)
                .allMatch(price -> price.getProductId().equals(35455))
                .allMatch(price -> price.getBrandId().equals(1))
                .allMatch(price -> !price.getStartDate().isAfter(applicationDate))
                .allMatch(price -> !price.getEndDate().isBefore(applicationDate));

        assertThat(result)
                .extracting(PriceEntity::getPriority)
                .containsExactlyInAnyOrder(0, 1);
    }

    @Test
    @DisplayName("Should return empty list when no prices match search criteria")
    void givenNonMatchingParameters_WhenFindByParameters_ThenReturnEmptyList() {
        OffsetDateTime applicationDate = OffsetDateTime.parse("2021-01-01T10:00:00Z");

        List<PriceEntity> result =
                priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        35455,
                        1,
                        applicationDate,
                        applicationDate
                );

        assertThat(result).isEmpty();
    }

}
