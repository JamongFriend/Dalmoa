package Project.Dalmoa.application;

import Project.Dalmoa.presentation.dto.exchange_rate.ExchangeRateResponse;
import Project.Dalmoa.domain.exchange.ExchangeRate;
import Project.Dalmoa.domain.exchange.ExchangeRateRepository;
import Project.Dalmoa.domain.subscribe.Currency;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExchangeRateService {

    public static final String EXCHANGE_RATE_CACHE = "exchangeRate";

    private final ExchangeRateRepository exchangeRateRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${exchange.api.key}")
    private String apiKey;

    @Value("${exchange.api.base-url}")
    private String baseUrl;

    // 외부 API에서 USD 기준 환율을 받아 DB에 저장 또는 업데이트 (스케줄러에서 호출)
    @Transactional
    public void updateExchangeRates() {
        String url = baseUrl + apiKey + "/latest/USD";
        try {
            ExchangeRateResponse response = restTemplate.getForObject(url, ExchangeRateResponse.class);
            if (response != null && "success".equals(response.getResult())) {
                Map<String, Double> rates = response.getConversion_rates();
                String baseCode = response.getBase_code();
                LocalDateTime now = LocalDateTime.now();

                rates.forEach((code, rate) -> {
                    exchangeRateRepository.findById(code)
                            .ifPresentOrElse(
                                    existing -> existing.updateRate(rate, now),
                                    () -> exchangeRateRepository.save(new ExchangeRate(code, rate, baseCode, now))
                            );
                });
                log.info("Exchange rates updated successfully at {}", now);
            }
        } catch (Exception e) {
            log.error("Failed to update exchange rates: {}", e.getMessage());
        }
    }

    // 환율 갱신 후 캐시 비우기 (updateExchangeRates 트랜잭션 커밋 이후에 호출해야 이전 값이 다시 캐싱되지 않음)
    @CacheEvict(value = EXCHANGE_RATE_CACHE, allEntries = true)
    public void evictExchangeRateCache() {
        log.info("Exchange rate cache evicted");
    }

    // DB에 저장된 USD 기준 환율로 해당 통화의 KRW 환율 계산 (캐시 적용)
    // - 예: USD -> KRW = rate(KRW) / rate(USD)
    @Cacheable(value = EXCHANGE_RATE_CACHE, key = "#currency")
    public double getKrwRate(Currency currency) {
        if (currency == Currency.KRW) return 1.0;

        ExchangeRate krw = exchangeRateRepository.findById(Currency.KRW.name())
                .orElseThrow(() -> new IllegalStateException("KRW 환율 정보가 없습니다."));
        ExchangeRate target = exchangeRateRepository.findById(currency.name())
                .orElseThrow(() -> new IllegalStateException(currency.name() + " 환율 정보가 없습니다."));

        return krw.getRate() / target.getRate();
    }

    // DB에 저장된 전체 환율 목록 조회
    public List<ExchangeRate> getAllExchangeRates() {
        return exchangeRateRepository.findAll();
    }
}
