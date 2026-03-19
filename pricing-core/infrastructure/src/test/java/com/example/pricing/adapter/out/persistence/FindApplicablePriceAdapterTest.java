package com.example.pricing.adapter.out.persistence;

import com.example.pricing.adapter.out.fixtures.PriceEntityMother;
import com.example.pricing.adapter.out.persistence.jpa.PriceEntity;
import com.example.pricing.adapter.out.persistence.jpa.PriceRepository;
import com.example.pricing.adapter.out.persistence.mapper.PriceEntityMapper;
import com.example.pricing.model.Money;
import com.example.pricing.model.PriceSearchCriteria;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.when;

@Slf4j
@ExtendWith(MockitoExtension.class)
public class FindApplicablePriceAdapterTest {

    @Mock
    private PriceRepository priceRepository;

    private FindApplicablePriceAdapter findApplicablePriceAdapter;

    private static final Integer PRODUCT_ID = 35455;
    private static final Integer BRAND_ID = 1;

    @BeforeEach
    void setUp() {
        findApplicablePriceAdapter = new FindApplicablePriceAdapter(priceRepository, Mappers.getMapper(PriceEntityMapper.class));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestParameters")
    @DisplayName("Given valid criteria, when findApplicablePrice is called, then return the applicable price")
    void givenValidCriteria_whenFindApplicablePrice_thenReturnApplicablePrice(TestParameters parameters) {

        log.info("Running test: {}", parameters.testName);
        List<PriceEntity> priceEntities = PriceEntityMother.zaraPricingCase();
        PriceSearchCriteria criteria = new PriceSearchCriteria(PRODUCT_ID, BRAND_ID, parameters.applicationDate);

        when(priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                criteria.productId(),
                criteria.brandId(),
                criteria.applicationDate(),
                criteria.applicationDate()
        )).thenReturn(
                priceEntities.stream()
                        .filter(price -> price.getProductId().equals(criteria.productId()))
                        .filter(price -> price.getBrandId().equals(criteria.brandId()))
                        .filter(price -> !price.getStartDate().isAfter(parameters.applicationDate))
                        .filter(price -> !price.getEndDate().isBefore(parameters.applicationDate))
                        .toList()
        );

        var result = findApplicablePriceAdapter.findApplicablePrice(criteria);

        assertThat(result).isPresent();
        assertThat(result.get().getRateId())
                .isEqualTo(parameters.expectedRateId);
        assertThat(result.get().getPrice()).isEqualTo(parameters.expectedPrice);

    }

    @Test
    @DisplayName("Given valid criteria with no applicable price, when findApplicablePrice is called, then return empty")
    void givenValidCriteriaWithNoApplicablePrice_whenFindApplicablePrice_thenReturnEmpty() {
        PriceSearchCriteria criteria = new PriceSearchCriteria(PRODUCT_ID, BRAND_ID, OffsetDateTime.parse("2021-01-01T00:00:00Z"));

        when(priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                criteria.productId(),
                criteria.brandId(),
                criteria.applicationDate(),
                criteria.applicationDate()
        )).thenReturn(List.of());

        var result = findApplicablePriceAdapter.findApplicablePrice(criteria);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Given a valid criteria when repository returns null, then returns empty")
    void givenValidCriteria_whenFindApplicablePrice_thenHandleNullRepositoryResponse() {
        PriceSearchCriteria criteria = new PriceSearchCriteria(PRODUCT_ID, BRAND_ID, OffsetDateTime.parse("2020-06-14T16:00:00Z"));

        when(priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                criteria.productId(),
                criteria.brandId(),
                criteria.applicationDate(),
                criteria.applicationDate()
        )).thenReturn(null);

        var result = findApplicablePriceAdapter.findApplicablePrice(criteria);
        assertThat(result).isEmpty();

    }

    @Test
    @DisplayName("Given a valid criteria when database error occurs, then throws exception")
    void givenValidCriteriaWithMultipleApplicablePrices_whenFindApplicablePrice_thenHandleDatabaseError() {
        PriceSearchCriteria criteria = new PriceSearchCriteria(PRODUCT_ID, BRAND_ID, OffsetDateTime.parse("2020-06-14T16:00:00Z"));

        when(priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                criteria.productId(),
                criteria.brandId(),
                criteria.applicationDate(),
                criteria.applicationDate()
        )).thenThrow(new RuntimeException("Database error"));

        assertThatThrownBy(() -> findApplicablePriceAdapter.findApplicablePrice(criteria))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
    }


    private static Stream<TestParameters> provideTestParameters() {
        return Stream.of(
                new TestParameters("should return base price when no overlapping higher priority", OffsetDateTime.parse("2020-06-14T10:00:00Z"), 1, new Money(new BigDecimal("35.50"), "EUR")),
                new TestParameters("should return higher priority price during overlapping period", OffsetDateTime.parse("2020-06-14T16:00:00Z"), 2, new Money(new BigDecimal("25.45"), "EUR")),
                new TestParameters("should fallback to base price after overlapping period ends", OffsetDateTime.parse("2020-06-14T21:00:00Z"), 1, new Money(new BigDecimal("35.50"), "EUR")),
                new TestParameters("should return correct price for second overlapping window", OffsetDateTime.parse("2020-06-15T10:00:00Z"), 3, new Money(new BigDecimal("30.50"), "EUR")),
                new TestParameters("should return last defined price after all periods", OffsetDateTime.parse("2020-06-16T21:00:00Z"), 4, new Money(new BigDecimal("38.95"), "EUR"))
        );
    }

    private record TestParameters(String testName, OffsetDateTime applicationDate, Integer expectedRateId,
                                  Money expectedPrice) {
    }

}
