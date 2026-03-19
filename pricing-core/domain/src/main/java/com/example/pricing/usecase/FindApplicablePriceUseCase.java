package com.example.pricing.usecase;

import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;

public interface FindApplicablePriceUseCase {

    Price findApplicablePrice(PriceSearchCriteria criteria);

}
