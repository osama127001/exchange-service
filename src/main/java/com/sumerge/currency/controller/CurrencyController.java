package com.sumerge.currency.controller;

import com.sumerge.currency.exception.BadRequestException;
import com.sumerge.currency.service.CurrencyExportService;
import com.sumerge.currency.service.CurrencyInsightsService;
import com.sumerge.currency.service.CurrencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class CurrencyController {

    private static final Logger logger = LoggerFactory.getLogger(CurrencyController.class);

    @Autowired
    private CurrencyService currencyService;
    @Autowired
    private CurrencyExportService currencyExportService;
    @Autowired
    private CurrencyInsightsService currencyInsightsService;

    @GetMapping("/api/rates/supported")
    public ResponseEntity<?> supported() {
        logger.error("Supported Bases Successfully fetched!");
        return ResponseEntity.ok(currencyService.getSupported());
    }

    @GetMapping("/api/rates/latest/{base}")
    public ResponseEntity<?> latest(@PathVariable String base) {
        if (!currencyService.getSupported().contains(base)) {
            logger.error("Base: {} is either wrong or not supported!", base);
            throw new BadRequestException("Base " + base +  " provided is either wrong or not supported. Check supported base for fetching exchange rates");
        }
        Map<String, Object> rates = currencyService.fetchRates(base);
        return ResponseEntity.ok(rates);
    }

    @GetMapping("/api/rates/latest/{base}/insights")
    public ResponseEntity<?> insights(@PathVariable String base) {
        if (!currencyService.getSupported().contains(base)) {
            logger.error("Base: {} is either wrong or not supported!", base);
            throw new BadRequestException("Base " + base +  " provided is either wrong or not supported. Check supported base for fetching exchange rates");
        }
        return currencyInsightsService.getInsights(base);
    }

    @GetMapping("/api/rates/export/{base}/{format}")
    public ResponseEntity<byte[]> exportRates(@PathVariable String base,
                                              @PathVariable String format) {
        if (!currencyService.getSupported().contains(base)) {
            logger.error("Base: {} is either wrong or not supported!", base);
            throw new BadRequestException("Base " + base +  " provided is either wrong or not supported. Check supported base for fetching exchange rates");
        }
        return currencyExportService.exportRates(base, format);
    }


}
