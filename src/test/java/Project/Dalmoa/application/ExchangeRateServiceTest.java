package Project.Dalmoa.application;

import Project.Dalmoa.domain.exchange.ExchangeRate;
import Project.Dalmoa.domain.exchange.ExchangeRateRepository;
import Project.Dalmoa.domain.subscribe.Currency;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExchangeRateServiceTest {

    private ExchangeRateService exchangeRateService;

    @Mock
    private ExchangeRateRepository exchangeRateRepository;

    @BeforeEach
    void setUp() {
        exchangeRateService = new ExchangeRateService(exchangeRateRepository);
    }

    @Test
    void getKrwRate_USD_기준_환율로_KRW_환율을_계산() {
        // given
        LocalDateTime now = LocalDateTime.now();
        when(exchangeRateRepository.findById("KRW")).thenReturn(Optional.of(new ExchangeRate("KRW", 1350.0, "USD", now)));
        when(exchangeRateRepository.findById("USD")).thenReturn(Optional.of(new ExchangeRate("USD", 1.0, "USD", now)));

        // when
        double result = exchangeRateService.getKrwRate(Currency.USD);

        // then
        assertThat(result).isEqualTo(1350.0);
    }

    @Test
    void getKrwRate_KRW는_DB조회없이_1을_반환() {
        // when
        double result = exchangeRateService.getKrwRate(Currency.KRW);

        // then
        assertThat(result).isEqualTo(1.0);
        verifyNoInteractions(exchangeRateRepository);
    }

    @Test
    void getKrwRate_환율정보_없으면_예외() {
        // given
        when(exchangeRateRepository.findById("KRW")).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> exchangeRateService.getKrwRate(Currency.USD))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("KRW 환율 정보가 없습니다.");
    }
}
