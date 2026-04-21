package org.example.proyectozara_smartpadel.domain.port.out;

import org.example.proyectozara_smartpadel.domain.model.Price;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PriceRepository {
    Optional<Price> findPrice(LocalDateTime date, Long productId, Long brandId);
}
