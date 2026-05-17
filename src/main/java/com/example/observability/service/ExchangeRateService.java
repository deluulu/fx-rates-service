package com.example.observability.service;

import com.example.observability.client.FrankfurterClient;
import com.example.observability.model.ExchangeRate;
import com.example.observability.model.FrankfurterResponse;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final FrankfurterClient frankfurterClient;
    private final ObservationRegistry observationRegistry;
    private final MeterRegistry meterRegistry;

    public ExchangeRate getRate(String base, String quote) {
        String normBase = base.toUpperCase();
        String normQuote = quote.toUpperCase();
        return Observation.createNotStarted("exchange.rate.lookup", observationRegistry)
                .lowCardinalityKeyValue("base", normBase)
                .lowCardinalityKeyValue("quote", normQuote)
                .observe(() -> {
                    log.info("Exchange rate lookup started base={} quote={}", normBase, normQuote);

                    FrankfurterResponse upstream = frankfurterClient.fetchRate(normBase, normQuote);

                    meterRegistry.counter("exchange.rate.requests.total",
                            "base", upstream.base(),
                            "quote", upstream.quote()).increment();

                    ExchangeRate result = new ExchangeRate(
                            upstream.base(),
                            upstream.quote(),
                            upstream.rate(),
                            Instant.now());

                    log.info("Exchange rate resolved base={} quote={} rate={}",
                            result.base(), result.quote(), result.rate());
                    return result;
                });
    }
}
