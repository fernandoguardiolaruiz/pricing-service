package com.example.pricing.usecase.impl;

import com.example.pricing.exception.PriceNotFoundException;
import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;
import com.example.pricing.port.FindApplicablePricePort;
import com.example.pricing.usecase.FindApplicablePriceUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindApplicablePriceUseCaseImpl implements FindApplicablePriceUseCase {

    private final FindApplicablePricePort findApplicablePricePort;

    @Override
    public Price findApplicablePrice(PriceSearchCriteria criteria) {
        log.debug("Finding applicable price for criteria: {}", criteria);
        return findApplicablePricePort.findApplicablePrice(criteria)
                .orElseThrow(() -> new PriceNotFoundException("No applicable price found for productId: " + criteria.productId() + ", brandId: " + criteria.brandId() + ", applicationDate: " + criteria.applicationDate()));
    }
}
