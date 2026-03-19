package com.example.pricing.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;

@Getter
@AllArgsConstructor
public class Price {

    private Integer productId;
    private Integer brandId;
    private Integer rateId;
    private Integer priority;
    private OffsetDateTime startDate;
    private OffsetDateTime endDate;
    private Money price;

}
