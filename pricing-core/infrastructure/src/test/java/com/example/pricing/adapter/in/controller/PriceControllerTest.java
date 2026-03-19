package com.example.pricing.adapter.in.controller;

import com.example.pricing.adapter.in.advice.PriceControllerAdvice;
import com.example.pricing.adapter.in.mapper.PriceDtoMapperImpl;
import com.example.pricing.api.PriceApi;
import com.example.pricing.model.Money;
import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;
import com.example.pricing.usecase.FindApplicablePriceUseCase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PriceController.class)
@Import({PriceController.class, PriceControllerAdvice.class, PriceDtoMapperImpl.class})
public class PriceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FindApplicablePriceUseCase findApplicablePriceUseCase;

    @Test
    @DisplayName("given valid request, when getApplicablePrice is called, then return 200 OK with price details")
    public void testGetApplicablePrice_Success() throws Exception {

        when(findApplicablePriceUseCase.findApplicablePrice(any(PriceSearchCriteria.class)))
                .thenReturn(new Price(35455, 1, 1, 0, OffsetDateTime.now(), OffsetDateTime.now().plusDays(1), new Money(BigDecimal.valueOf(35.50), "EUR")));

        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "2020-06-14T10:00:00Z")
                        .param("productId", "35455")
                        .param("brandId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(35455))
                .andExpect(jsonPath("$.brandId").value(1))
                .andExpect(jsonPath("$.price.amount").value(35.50))
                .andExpect(jsonPath("$.price.currency").value("EUR"));
    }

    @Test
    @DisplayName("given non-existing price, when getApplicablePrice is called, then return 404 Not Found")
    public void testGetApplicablePrice_PriceNotFound() throws Exception {
        when(findApplicablePriceUseCase.findApplicablePrice(any(PriceSearchCriteria.class)))
                .thenThrow(new com.example.pricing.exception.PriceNotFoundException("No applicable price found for the given criteria"));

        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "2020-06-14T10:00:00Z")
                        .param("productId", "35455")
                        .param("brandId", "1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("Price not found"))
                .andExpect(jsonPath("$.message").value("No applicable price found for the given criteria"));
    }

    @Test
    @DisplayName("given invalid applicationDate, when getApplicablePrice is called, then return 400 Bad Request")
    public void testGetApplicablePrice_InvalidApplicationDate() throws Exception {
        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "invalid-date")
                        .param("productId", "35455")
                        .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("Validation error"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'applicationDate'"))
                .andExpect(jsonPath("$.details[0]").value("Parameter 'applicationDate' must have a valid format"));
    }

    @Test
    @DisplayName("given null productId, when getApplicablePrice is called, then return 400 Bad Request")
    public void testGetApplicablePrice_NullProductId() throws Exception {
        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "2020-06-14T10:00:00Z")
                        .param("brandId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("Validation error"))
                .andExpect(jsonPath("$.message").value("Missing required request parameter"))
                .andExpect(jsonPath("$.details[0]").value("Parameter 'productId' is required"));

    }

    @Test
    @DisplayName("given negativa prodductId and brandId, when getApplicablePrice is called, then return 400 Bad Request")
    public void testGetApplicablePrice_NegativeProductIdAndBrandId() throws Exception {
        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "2020-06-14T10:00:00Z")
                        .param("productId", "-1")
                        .param("brandId", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("Validation error"))
                .andExpect(jsonPath("$.message").value("Invalid request parameters"))
                .andExpect(jsonPath("$.details[*]")
                        .value(hasItem(containsString("productId: must be greater than or equal to 1"))))
                .andExpect(jsonPath("$.details[*]")
                        .value(hasItem(containsString("brandId: must be greater than or equal to 1"))));
    }

    @Test
    @DisplayName("given unexpected error, when getApplicablePrice is called, then return 500 Internal Server Error")
    public void testGetApplicablePrice_UnexpectedError() throws Exception {
        when(findApplicablePriceUseCase.findApplicablePrice(any(PriceSearchCriteria.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        mockMvc.perform(get(PriceApi.PATH_GET_APPLICABLE_PRICE)
                        .param("applicationDate", "2020-06-14T10:00:00Z")
                        .param("productId", "35455")
                        .param("brandId", "1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred. Please try again later."));
    }
}





