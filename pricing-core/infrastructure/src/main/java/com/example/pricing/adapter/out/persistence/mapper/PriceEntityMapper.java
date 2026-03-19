package com.example.pricing.adapter.out.persistence.mapper;

import com.example.pricing.model.Price;
import com.example.pricing.adapter.out.persistence.jpa.PriceEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PriceEntityMapper {

    @Mapping(target = "price.amount", source = "price")
    @Mapping(target = "price.currency", source = "currency")
    Price toDomain(PriceEntity priceEntity);

}
