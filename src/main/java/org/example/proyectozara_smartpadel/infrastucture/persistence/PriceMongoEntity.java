package org.example.proyectozara_smartpadel.infrastucture.persistence;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "prices")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PriceMongoEntity {
    @Id
    private Long id;

    private Long brandId;

    private int priceList;

    private LocalDateTime startDate;

    private Long productId;

    private int priority;

    private LocalDateTime endDate;

    private double price;
    private String curr;
}


