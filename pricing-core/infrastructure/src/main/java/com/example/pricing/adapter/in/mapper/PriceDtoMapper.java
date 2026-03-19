package com.example.pricing.adapter.in.mapper;

import com.example.pricing.dto.PriceDto;
import com.example.pricing.model.Price;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PriceDtoMapper {

    PriceDto toDto(Price price);

}
