package com.example.pricing.boot;

import com.example.pricing.dto.PriceDto;
import com.example.pricing.model.Money;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
public class FindApplicablePriceIT {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = JsonMapper.builder()
            .findAndAddModules()
            .build();

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestParametersWithName")
    @DisplayName("Should return applicable price for given application date, product id and brand id")
    void shouldReturnApplicablePrice(final TestParametersWithName parametersWithName) throws Exception {

        TestParameters parameters = parametersWithName.parameters();
        MvcResult mvcResult = mockMvc.perform(get("/prices")
                        .param("applicationDate", parameters.applicationDate.toString())
                        .param("productId", parameters.productId.toString())
                        .param("brandId", parameters.brandId.toString()))
                .andExpect(status().isOk())
                .andReturn();

        PriceDto priceDto = objectMapper.readValue(mvcResult.getResponse().getContentAsString(), PriceDto.class);

        assertThat(priceDto.getProductId()).isEqualTo(parameters.productId());
        assertThat(priceDto.getBrandId()).isEqualTo(parameters.brandId());
        assertThat(priceDto.getPrice()).usingRecursiveComparison().isEqualTo(parameters.expectedPrice());
    }

    @Test
    @DisplayName("Should return 404 when no applicable price is found")
    void shouldReturn404WhenNoApplicablePriceIsFound() throws Exception {
        mockMvc.perform(get("/prices")
                        .param("applicationDate", OffsetDateTime.parse("2021-01-01T00:00:00Z").toString())
                        .param("productId", "99999")
                        .param("brandId", "99"))
                .andExpect(status().isNotFound());
    }

    private static Stream<TestParametersWithName> provideTestParametersWithName() {
        AtomicInteger counter = new AtomicInteger(1);
        return provideTestParameters()
                .map(parameters -> new TestParametersWithName(
                        getTestName("Test: " + counter.getAndIncrement(), parameters),
                        parameters));
    }


    private static Stream<TestParameters> provideTestParameters() {
        return Stream.of(
                new TestParameters(OffsetDateTime.parse("2020-06-14T10:00:00Z"), 35455, 1, new Money(new BigDecimal("35.50"), "EUR")),
                new TestParameters(OffsetDateTime.parse("2020-06-14T16:00:00Z"), 35455, 1, new Money(new BigDecimal("25.45"), "EUR")),
                new TestParameters(OffsetDateTime.parse("2020-06-14T21:00:00Z"), 35455, 1, new Money(new BigDecimal("35.50"), "EUR")),
                new TestParameters(OffsetDateTime.parse("2020-06-15T10:00:00Z"), 35455, 1, new Money(new BigDecimal("30.50"), "EUR")),
                new TestParameters(OffsetDateTime.parse("2020-06-16T21:00:00Z"), 35455, 1, new Money(new BigDecimal("38.95"), "EUR"))
        );
    }

    private static String getTestName(String test, TestParameters parameters) {
        OffsetDateTime date = parameters.applicationDate();

        return String.format("%s, petición a las %02d:%02d del día %d del producto %d para la brand %d",
                test,
                date.getHour(),
                date.getMinute(),
                date.getDayOfMonth(),
                parameters.productId(),
                parameters.brandId());
    }


    private record TestParameters(OffsetDateTime applicationDate, Integer productId,
                                  Integer brandId,
                                  Money expectedPrice) {
    }

    private record TestParametersWithName(String testName, TestParameters parameters) {
    }

}
