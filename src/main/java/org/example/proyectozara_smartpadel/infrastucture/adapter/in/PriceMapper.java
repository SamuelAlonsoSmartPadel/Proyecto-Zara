package org.example.proyectozara_smartpadel.infrastucture.adapter.in;

import org.example.proyectozara_smartpadel.domain.model.Price;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PriceMapper {
    PriceResponseDTO toResponseDTO(Price price);
}
