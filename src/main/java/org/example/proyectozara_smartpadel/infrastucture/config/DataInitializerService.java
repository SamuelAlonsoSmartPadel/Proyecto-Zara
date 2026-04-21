package org.example.proyectozara_smartpadel.infrastucture.config;

import org.example.proyectozara_smartpadel.infrastucture.persistence.PriceMongoEntity;
import org.example.proyectozara_smartpadel.infrastucture.persistence.PriceMongoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataInitializerService {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializerService.class);
    private final PriceMongoRepository priceMongoRepository;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DataInitializerService(PriceMongoRepository priceMongoRepository) {
        this.priceMongoRepository = priceMongoRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initializeData() {
        logger.info("Verificando si es necesario inicializar datos en MongoDB...");
        
        try {
            // Solo inicializar si la colección está vacía
            if (priceMongoRepository.count() == 0) {
                logger.info("Colección 'prices' vacía. Inicializando datos desde data.sql...");
                insertInitialData();
                logger.info("Datos inicializados exitosamente en MongoDB");
            } else {
                logger.info("La colección 'prices' ya contiene datos. Omitiendo inicialización.");
            }
        } catch (Exception e) {
            logger.warn("No se pudo inicializar los datos (probablemente por autenticación): {}", e.getMessage());
            logger.info("Si MongoDB requiere autenticación, agrega credenciales a application.yml");
        }
    }

    private void insertInitialData() {
        List<PriceMongoEntity> prices = new ArrayList<>();

        // Datos del archivo data.sql
        prices.add(createPrice(1L, 1L, "2020-06-14 00:00:00", "2020-12-31 23:59:59", 1, 35455L, 0, 35.50, "EUR"));
        prices.add(createPrice(2L, 1L, "2020-06-14 15:00:00", "2020-06-14 18:30:00", 2, 35455L, 1, 25.45, "EUR"));
        prices.add(createPrice(3L, 1L, "2020-06-15 00:00:00", "2020-06-15 11:00:00", 3, 35455L, 1, 30.50, "EUR"));
        prices.add(createPrice(4L, 1L, "2020-06-15 16:00:00", "2020-12-31 23:59:59", 4, 35455L, 1, 38.95, "EUR"));

        priceMongoRepository.saveAll(prices);
    }

    private PriceMongoEntity createPrice(Long id, Long brandId, String startDate, String endDate,
                                         int priceList, Long productId, int priority, double price, String curr) {
        PriceMongoEntity entity = new PriceMongoEntity();
        entity.setId(id);
        entity.setBrandId(brandId);
        entity.setStartDate(LocalDateTime.parse(startDate, DATE_FORMATTER));
        entity.setEndDate(LocalDateTime.parse(endDate, DATE_FORMATTER));
        entity.setPriceList(priceList);
        entity.setProductId(productId);
        entity.setPriority(priority);
        entity.setPrice(price);
        entity.setCurr(curr);
        return entity;
    }
}



