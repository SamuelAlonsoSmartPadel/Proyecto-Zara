    package org.example.proyectozara_smartpadel.infrastucture.persistence;



    import jakarta.persistence.*;
    import lombok.AllArgsConstructor;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.Setter;

    import java.time.LocalDateTime;

    @Entity
    @Table(name = "price_jpa_entity")
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    public class PriceJpaEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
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

