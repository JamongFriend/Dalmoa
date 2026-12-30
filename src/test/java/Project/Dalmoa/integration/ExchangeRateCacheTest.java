package Project.Dalmoa.integration;

import Project.Dalmoa.application.CalculationService;
import Project.Dalmoa.application.ExchangeRateService;
import Project.Dalmoa.domain.exchange.ExchangeRate;
import Project.Dalmoa.domain.exchange.ExchangeRateRepository;
import Project.Dalmoa.domain.subscribe.Currency;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * CalculationService -> ExchangeRateService 호출이 Spring 프록시를 거쳐
 * (1) 두 번째 조회부터 캐시된 환율을 사용하고, (2) 캐시를 비우면 DB의 최신 환율을 다시 읽는지 검증한다.
 */
@SpringBootTest
class ExchangeRateCacheTest {

    @Autowired
    private CalculationService calculationService;

    @Autowired
    private ExchangeRateService exchangeRateService;

    @Autowired
    private ExchangeRateRepository exchangeRateRepository;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        exchangeRateRepository.save(new ExchangeRate("KRW", 1350.0, "USD", now));
        exchangeRateRepository.save(new ExchangeRate("USD", 1.0, "USD", now));
        exchangeRateService.evictExchangeRateCache();
    }

    @AfterEach
    void tearDown() {
        exchangeRateRepository.deleteAll();
        exchangeRateService.evictExchangeRateCache();
    }

    @Test
    void 캐시된_환율은_DB가_바뀌어도_유지되고_캐시를_비우면_갱신된다() {
        // given: 최초 조회로 캐시 적재
        assertThat(calculationService.getExchangeRate(Currency.USD)).isEqualTo(1350.0);

        // when: DB 환율 변경
        ExchangeRate krw = exchangeRateRepository.findById("KRW").orElseThrow();
        krw.updateRate(1400.0, LocalDateTime.now());
        exchangeRateRepository.save(krw);

        // then: 캐시 유지
        assertThat(calculationService.getExchangeRate(Currency.USD)).isEqualTo(1350.0);

        // when: 캐시 비우기 (스케줄러 갱신 이후 동작)
        exchangeRateService.evictExchangeRateCache();

        // then: 최신 환율 반영
        assertThat(calculationService.getExchangeRate(Currency.USD)).isEqualTo(1400.0);
    }
}
