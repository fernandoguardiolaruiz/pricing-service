package com.example.pricing.adapter.out.persistence;

import com.example.pricing.adapter.out.persistence.jpa.PriceEntity;
import com.example.pricing.adapter.out.persistence.jpa.PriceRepository;
import com.example.pricing.adapter.out.persistence.mapper.PriceEntityMapper;
import com.example.pricing.model.Price;
import com.example.pricing.model.PriceSearchCriteria;
import com.example.pricing.port.FindApplicablePricePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindApplicablePriceAdapter implements FindApplicablePricePort {

    private final PriceRepository priceRepository;
    private final PriceEntityMapper priceEntityMapper;

    @Override
    public Optional<Price> findApplicablePrice(PriceSearchCriteria criteria) {
        List<PriceEntity> priceCandidates = priceRepository.findByProductIdAndBrandIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                criteria.productId(),
                criteria.brandId(),
                criteria.applicationDate(),
                criteria.applicationDate()
        );

        return Optional.ofNullable(priceCandidates).orElse(List.of()).stream()
                .max(
                        Comparator.comparing(PriceEntity::getPriority)
                                .thenComparing(PriceEntity::getStartDate)
                )
                .map(priceEntityMapper::toDomain);

    }
}
