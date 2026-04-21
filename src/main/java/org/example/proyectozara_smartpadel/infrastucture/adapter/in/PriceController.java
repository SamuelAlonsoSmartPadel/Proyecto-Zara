package org.example.proyectozara_smartpadel.infrastucture.adapter.in;

import org.example.proyectozara_smartpadel.application.usecase.GetPriceUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/prices")
public class PriceController {
    private final GetPriceUseCase getPriceUseCase;

    public PriceController(GetPriceUseCase getPriceUseCase) {
        this.getPriceUseCase = getPriceUseCase;
    }

    @GetMapping("/prices")
    public ResponseEntity<PriceResponseDTO> getPrice(
            @RequestParam LocalDateTime date,
            @RequestParam Long productId,
            @RequestParam Long brandId) {

        return getPriceUseCase.findPrice(date, productId, brandId)
                .map(price -> ResponseEntity.ok(new PriceResponseDTO(
                        price.getProductId(),
                        price.getBrandId(),
                        price.getPriceList(),
                        price.getStartDate(),
                        price.getEndDate(),
                        price.getPrice()
                )))
                .orElse(ResponseEntity.notFound().build());
    }


}
