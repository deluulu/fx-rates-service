package com.example.observability;

import com.example.observability.client.FrankfurterClient;
import com.example.observability.model.FrankfurterResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExchangeRateControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    FrankfurterClient frankfurterClient;

    @Test
    void getRate_returnsExchangeRate() throws Exception {
        when(frankfurterClient.fetchRate("USD", "EUR"))
                .thenReturn(new FrankfurterResponse("USD", "EUR", new BigDecimal("0.9234")));

        mvc.perform(get("/api/v1/rates/USD/EUR"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("USD"))
                .andExpect(jsonPath("$.quote").value("EUR"))
                .andExpect(jsonPath("$.rate").value(0.9234));
    }

    @Test
    void getRate_normalisesCurrenciesToUppercase() throws Exception {
        when(frankfurterClient.fetchRate("GBP", "JPY"))
                .thenReturn(new FrankfurterResponse("GBP", "JPY", new BigDecimal("195.12")));

        mvc.perform(get("/api/v1/rates/gbp/jpy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.base").value("GBP"))
                .andExpect(jsonPath("$.quote").value("JPY"));
    }
}
