package org.example.proyectozara_smartpadel;

import org.example.proyectozara_smartpadel.application.usecase.GetPriceUseCase;
import org.example.proyectozara_smartpadel.domain.model.Price;
import org.example.proyectozara_smartpadel.domain.port.out.PriceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
public class GetPriceUseCaseTest {

    @Mock
    private PriceRepository priceRepository;

    @InjectMocks
    private GetPriceUseCase getPriceUseCase;

    @Test
    void test1_peticion10h_dia14(){
        LocalDateTime date = LocalDateTime.of(2020, 6, 14, 10, 0);
        Price price = new Price();
        price.setPriceList(1);
        price.setPrice(35.50);

        when(priceRepository.findPrice(date, 35455L, 1L))
                .thenReturn(Optional.of(price));

        Optional<Price> resultado = getPriceUseCase.findPrice(date, 35455L, 1L);

        assertThat(resultado.get().getPrice()).isEqualTo(35.50);
        assertThat(resultado.get().getPriceList()).isEqualTo(1);
    }

    @Test
    void test2_peticion16h_dia14(){
        LocalDateTime date = LocalDateTime.of(2020, 6, 14, 16, 0);
        Price price = new Price();
        price.setPriceList(2);
        price.setPrice(25.45);

        when(priceRepository.findPrice(date, 35455L, 1L))
                .thenReturn(Optional.of(price));

        Optional<Price> resultado = getPriceUseCase.findPrice(date, 35455L, 1L);

        assertThat(resultado.get().getPrice()).isEqualTo(25.45);
        assertThat(resultado.get().getPriceList()).isEqualTo(2);
    }

    @Test
    void test3_peticion21h_dia14(){
        LocalDateTime date = LocalDateTime.of(2020, 6, 14, 21, 0);
        Price price = new Price();
        price.setPriceList(1);
        price.setPrice(35.50);

        when(priceRepository.findPrice(date, 35455L, 1L))
                .thenReturn(Optional.of(price));

        Optional<Price> resultado = getPriceUseCase.findPrice(date, 35455L, 1L);

        assertThat(resultado.get().getPrice()).isEqualTo(35.50);
        assertThat(resultado.get().getPriceList()).isEqualTo(1);
    }

    @Test
    void test4_peticion10h_dia15(){
        LocalDateTime date = LocalDateTime.of(2020, 6, 15, 10, 0);
        Price price = new Price();
        price.setPriceList(3);
        price.setPrice(30.50);

        when(priceRepository.findPrice(date, 35455L, 1L))
                .thenReturn(Optional.of(price));

        Optional<Price> resultado = getPriceUseCase.findPrice(date, 35455L, 1L);

        assertThat(resultado.get().getPrice()).isEqualTo(30.50);
        assertThat(resultado.get().getPriceList()).isEqualTo(3);
    }

    @Test
    void test5_peticion21h_dia16(){
        LocalDateTime date = LocalDateTime.of(2020, 6, 16, 21, 0);
        Price price = new Price();
        price.setPriceList(4);
        price.setPrice(38.95);

        when(priceRepository.findPrice(date, 35455L, 1L))
                .thenReturn(Optional.of(price));

        Optional<Price> resultado = getPriceUseCase.findPrice(date, 35455L, 1L);

        assertThat(resultado.get().getPrice()).isEqualTo(38.95);
        assertThat(resultado.get().getPriceList()).isEqualTo(4);
    }


}
