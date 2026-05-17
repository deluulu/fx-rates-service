package com.example.observability.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Maps the Frankfurter v2 response: GET /v2/rate/{base}/{quote}
 * {"base":"USD","quote":"EUR","rate":0.9234}
 */
public record FrankfurterResponse(
        @JsonProperty("base")  String base,
        @JsonProperty("quote") String quote,
        @JsonProperty("rate")  BigDecimal rate
) {}
