package com.example.pricing.port;

import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;

import java.util.Optional;

public interface FindApplicablePricePort {

    Optional<Price> findApplicablePrice(PriceSearchCriteria criteria);

}
