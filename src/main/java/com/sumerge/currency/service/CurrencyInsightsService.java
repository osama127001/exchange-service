package com.sumerge.currency.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CurrencyInsightsService {

    @Autowired
    private CurrencyService currencyService;

    public ResponseEntity<Map<String, Object>> getInsights(String base) {
        Map<String, Object> insights = new HashMap<>();
        Map<String, Object> rates = currencyService.fetchRates(base);
        LinkedHashMap<String, Object> ascendingRates = rates.entrySet()
                .stream()
                .sorted(Comparator.comparingDouble(e -> Double.parseDouble(e.getValue().toString())))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new));
        setTop3StrongestAndWeakestCurrencies(insights, ascendingRates);
        double averageExchangeRate = getAverageExchangeRate(ascendingRates);
        insights.put("Average Exchange Rate", averageExchangeRate);
        double volatilityIndex = getVolatilityIndex(averageExchangeRate, ascendingRates);
        insights.put("Volatility Index", volatilityIndex);
        insights.put("Currency Stability Score", getCurrencyStabilityScore(volatilityIndex));
        return ResponseEntity.ok(insights);
    }

    private void setTop3StrongestAndWeakestCurrencies(Map<String, Object> insights,
                                            LinkedHashMap<String, Object> ascendingRates) {
        List<Map.Entry<String, Object>> entries = new ArrayList<>(ascendingRates.entrySet());
        List<Map.Entry<String, Object>> first3 = entries.subList(0, Math.min(3, entries.size()));
        List<Map.Entry<String, Object>> last3 = entries.subList(Math.max(entries.size() - 3, 0), entries.size());
        insights.put("Top 3 Strongest Currencies", first3);
        insights.put("Top 3 Weakest Currencies", last3);
    }

    private double getAverageExchangeRate(LinkedHashMap<String, Object> ascendingRates) {
        int count = ascendingRates.size() + 1;
        double sum = 0D;
        for (Object value : ascendingRates.values()) {
            sum = sum + Double.parseDouble(value.toString());
        }
        return sum/count;
    }

    private double getVolatilityIndex(double average,
                                    LinkedHashMap<String, Object> ascendingRates) {
        List<Double> rates = new ArrayList<>();
        for (Object value : ascendingRates.values()) {
            rates.add(Double.parseDouble(value.toString()));
        }
        double max = Collections.max(rates);
        double min = Collections.min(rates);
        double difference = max - min;
        return difference/average;
    }

    private double getCurrencyStabilityScore(double volatilityIndex) {
        return 100 - (volatilityIndex*100);
    }
}
