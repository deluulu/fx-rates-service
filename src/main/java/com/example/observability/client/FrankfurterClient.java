package com.example.observability.client;

import com.example.observability.exception.ExchangeRateException;
import com.example.observability.model.FrankfurterResponse;
import io.micrometer.observation.annotation.Observed;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Thin wrapper around the Frankfurter v2 API.
 * Each call runs inside its own child span via @Observed.
 */
@Slf4j
@Component
public class FrankfurterClient {

    private final RestClient restClient;

    public FrankfurterClient(RestClient.Builder builder) {
        this.restClient = builder
                .baseUrl("https://api.frankfurter.dev")
                .build();
    }

    @Observed(name = "frankfurter.rate.fetch",
              contextualName = "fetch-exchange-rate",
              lowCardinalityKeyValues = {"client", "frankfurter"})
    public FrankfurterResponse fetchRate(String base, String quote) {
        log.info("Fetching exchange rate base={} quote={}", base, quote);
        try {
            FrankfurterResponse response = restClient.get()
                    .uri("/v2/rate/{base}/{quote}", base.toUpperCase(), quote.toUpperCase())
                    .retrieve()
                    .body(FrankfurterResponse.class);

            log.info("Received rate base={} quote={} rate={}", base, quote,
                    response != null ? response.rate() : null);
            return response;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ExchangeRateException(
                    "Currency pair not found: %s/%s".formatted(base, quote), e);
        } catch (Exception e) {
            throw new ExchangeRateException(
                    "Failed to fetch rate for %s/%s".formatted(base, quote), e);
        }
    }
}
