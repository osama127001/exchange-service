package com.sumerge.currency.service;

import com.sumerge.currency.exception.ResourceNotFoundException;
import com.sumerge.currency.feign.ExchangeRateApiClient;
import com.sumerge.currency.feign.FrankfurterApiClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CurrencyService {

    @Autowired
    private ExchangeRateApiClient exchangeRateApiClient;
    @Autowired
    private FrankfurterApiClient frankfurterApiClient;

    private static final Logger logger = LoggerFactory.getLogger(CurrencyService.class);
    private final List<String> SUPPORTED = Arrays.asList("USD", "EUR", "GBP", "JPY", "CHF", "CAD", "AUD", "NZD");

    public List<String> getSupported() {
        return SUPPORTED;
    }

    @Cacheable(value = "exchangeRates", key = "#base")
    public Map<String, Object> fetchRates(String base) {
        logger.info("Cache Miss, Fetching exchange data from API");
        return tryFetchRates(base, exchangeRateApiClient, "ExchangeRateAPI")
                .or(() -> tryFetchRates(base, frankfurterApiClient, "FrankfurterApiClient"))
                .orElseThrow(() -> new ResourceNotFoundException("Could not get exchange rates from all sources"));
    }

    private Optional<Map<String, Object>> tryFetchRates(String base, Object apiClient, String source) {
        try {
            Map<String, Object> response =
                    (apiClient instanceof ExchangeRateApiClient)
                            ? ((ExchangeRateApiClient) apiClient).getRates(base)
                            : ((FrankfurterApiClient) apiClient).getRates(base);

            @SuppressWarnings("unchecked")
            Map<String, Object> rates = (Map<String, Object>) response.get("rates");

            if (rates == null || rates.isEmpty()) {
                logger.info("{} returned empty exchange rates for base: {}", source, base);
                return Optional.empty();
            }
            logger.info("{} successfully returned exchange rates for base: {}", source, base);
            return Optional.of(rates);
        } catch (Exception ex) {
            logger.error("Error returning exchange rates from source: {} and base: {}", source, base, ex);
            return Optional.empty();
        }
    }
}
