package org.example.proyectozara_smartpadel.infrastucture.adapter.out;

import org.example.proyectozara_smartpadel.domain.model.Price;
import org.example.proyectozara_smartpadel.domain.port.out.PriceRepository;
import org.example.proyectozara_smartpadel.infrastucture.persistence.PriceMongoEntity;
import org.example.proyectozara_smartpadel.infrastucture.persistence.PriceMongoRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class PriceMongoAdapter implements PriceRepository {
    private PriceMongoRepository priceMongoRepository;

    public PriceMongoAdapter(PriceMongoRepository priceMongoRepository) {
        this.priceMongoRepository = priceMongoRepository;
    }

    @Override
    public Optional<Price> findPrice(LocalDateTime date, Long productId, Long brandId) {
        List<PriceMongoEntity> results = priceMongoRepository.findApplicablePrice(productId, brandId, date);

        if (results.isEmpty()) {
            return Optional.empty();
        }

        // Ordenar por priority descendente para obtener el de mayor prioridad
        PriceMongoEntity entity = results.stream()
                .max((a, b) -> Integer.compare(a.getPriority(), b.getPriority()))
                .orElse(results.get(0));

        Price price = new Price(
                entity.getBrandId(),
                entity.getPriceList(),
                entity.getStartDate(),
                entity.getProductId(),
                entity.getPriority(),
                entity.getEndDate(),
                entity.getPrice(),
                entity.getCurr()
        );

        return Optional.of(price);
    }
}



