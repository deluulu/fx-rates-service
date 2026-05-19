package com.example.observability.resource;

import com.example.observability.exception.ExchangeRateException;
import com.example.observability.model.ExchangeRate;
import com.example.observability.service.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/api/v1/rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    /**
     * GET /api/v1/rates/{base}/{quote}
     * Returns the current exchange rate between two currencies.
     *
     * Example: GET /api/v1/rates/USD/EUR
     */
    @GetMapping("/{base}/{quote}")
    public ResponseEntity<ExchangeRate> getRate(
            @PathVariable String base,
            @PathVariable String quote) {

        log.info("Incoming rate request base={} quote={}", base, quote);
        ExchangeRate rate = exchangeRateService.getRate(base, quote);
        return ResponseEntity.ok(rate);
    }

    @ExceptionHandler(ExchangeRateException.class)
    public ResponseEntity<ProblemDetail> handleExchangeRateException(ExchangeRateException ex) {
        log.warn("Exchange rate error: {}", ex.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_GATEWAY, ex.getMessage());
        problem.setType(URI.create("https://api.frankfurter.dev"));
        problem.setTitle("Exchange Rate Unavailable");
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(problem);
    }
}
