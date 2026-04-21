package org.example.proyectozara_smartpadel.infrastucture.persistence;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PriceMongoRepository extends MongoRepository<PriceMongoEntity, Long> {
    @Query("{ productId: ?0, brandId: ?1, startDate: { $lte: ?2 }, endDate: { $gte: ?2 } }")
    List<PriceMongoEntity> findApplicablePrice(
            Long productId,
            Long brandId,
            LocalDateTime date
    );
}


