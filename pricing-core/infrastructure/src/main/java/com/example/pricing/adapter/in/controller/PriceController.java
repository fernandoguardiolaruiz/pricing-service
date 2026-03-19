package com.example.pricing.adapter.in.controller;

import com.example.pricing.adapter.in.mapper.PriceDtoMapper;
import com.example.pricing.api.PriceApi;
import com.example.pricing.dto.PriceDto;
import com.example.pricing.model.PriceSearchCriteria;
import com.example.pricing.usecase.FindApplicablePriceUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;

import static org.springframework.http.ResponseEntity.ok;

@Slf4j
@RestController
@RequiredArgsConstructor
public class PriceController implements PriceApi {

    private final FindApplicablePriceUseCase findApplicablePriceUseCase;
    private final PriceDtoMapper priceDtoMapper;

    @Override
    public ResponseEntity<PriceDto> getApplicablePrice(
            OffsetDateTime applicationDate,
            Integer productId,
            Integer brandId) {
        log.debug("Received request to get applicable price for productId={}, brandId={}, applicationDate={}", productId, brandId, applicationDate);
        var price = findApplicablePriceUseCase.findApplicablePrice(new PriceSearchCriteria(productId, brandId, applicationDate));
        return ok(priceDtoMapper.toDto(price));
    }
}
