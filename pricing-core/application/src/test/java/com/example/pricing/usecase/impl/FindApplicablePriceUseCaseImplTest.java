package com.example.pricing.usecase.impl;

import com.example.pricing.exception.PriceNotFoundException;
import com.example.pricing.model.Money;
import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;
import com.example.pricing.port.FindApplicablePricePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindApplicablePriceUseCaseImplTest {

    @Mock
    private FindApplicablePricePort findApplicablePricePort;

    private FindApplicablePriceUseCaseImpl findApplicablePriceUseCase;

    @BeforeEach
    void setUp() {
        findApplicablePriceUseCase = new FindApplicablePriceUseCaseImpl(findApplicablePricePort);
    }

    @Test
    @DisplayName("Given valid criteria, when findApplicablePrice is called, then return the applicable price")
    void givenValidCriteria_whenFindApplicablePrice_thenReturnApplicablePrice() {

        var criteria = new PriceSearchCriteria(
                35455,
                1,
                OffsetDateTime.parse("2020-06-14T10:00:00Z")
        );

        var expectedPrice = buildFixedPrice();

        when(findApplicablePricePort.findApplicablePrice(criteria))
                .thenReturn(Optional.of(expectedPrice));

        var price = findApplicablePriceUseCase.findApplicablePrice(criteria);

        assertThat(price)
                .isNotNull()
                .usingRecursiveComparison()
                .isEqualTo(expectedPrice);

        verify(findApplicablePricePort).findApplicablePrice(criteria);
    }

    @Test
    @DisplayName("Given valid criteria with no applicable price, when findApplicablePrice is called, then throw PriceNotFoundException")
    void givenValidCriteriaWithNoApplicablePrice_whenFindApplicablePrice_thenThrowPriceNotFoundException() {

        var criteria = new PriceSearchCriteria(
                35455,
                1,
                OffsetDateTime.parse("2021-01-01T00:00:00Z")
        );

        when(findApplicablePricePort.findApplicablePrice(criteria))
                .thenReturn(Optional.empty());

        assertThrows(PriceNotFoundException.class, () ->
                findApplicablePriceUseCase.findApplicablePrice(criteria)
        );

        verify(findApplicablePricePort).findApplicablePrice(criteria);
    }

    private Price buildFixedPrice() {
        return new Price(
                35455,
                1,
                2,
                1,
                OffsetDateTime.parse("2020-06-14T00:00:00Z"),
                OffsetDateTime.parse("2020-12-31T23:59:59Z"),
                new Money(BigDecimal.valueOf(35.50), "EUR")
        );
    }
}