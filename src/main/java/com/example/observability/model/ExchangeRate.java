package com.example.observability.model;

import java.math.BigDecimal;
import java.time.Instant;

public record ExchangeRate(
        String base,
        String quote,
        BigDecimal rate,
        Instant fetchedAt
) {}
