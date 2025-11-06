package com.sumerge.currency.service;

import com.sumerge.currency.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CurrencyExportService {

    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("csv", "json", "txt");
    private static final Logger logger = LoggerFactory.getLogger(CurrencyExportService.class);

    @Autowired
    private CurrencyService currencyService;

    public ResponseEntity<byte[]> exportRates(String base, String format) {
        format = format.toLowerCase();
        if (!SUPPORTED_FORMATS.contains(format)) {
            logger.warn("Currency format: {} is not supported", format);
            throw new BadRequestException("Export format is wrong, Format should be csv, json or txt");
        }
        byte[] fileContent = new byte[0];
        String filename = base + "_rates." + format.toLowerCase();
        String contentType = "";
        Map<String, Object> rates = currencyService.fetchRates(base);
        switch (format) {
            case "json" -> {
                String json = toJson(rates);
                fileContent = json.getBytes();
                contentType = MediaType.APPLICATION_JSON_VALUE;
            }
            case "csv" -> {
                String csv = toCsv(rates);
                fileContent = csv.getBytes();
                contentType = "text/csv";
            }
            case "txt" -> {
                String txt = toPlainText(rates);
                fileContent = txt.getBytes();
                contentType = MediaType.TEXT_PLAIN_VALUE;
            }
        }
        logger.info("Exporting exchange rates in {} format!", format);
        return ResponseEntity
                .ok()
                .header("Content-Disposition", "attachment; filename=" + filename)
                .header("Content-Type", contentType)
                .body(fileContent);
    }


    private String toPlainText(Map<String, Object> rates) {
        return rates.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue())
                .collect(Collectors.joining("\n"));
    }

    private String toCsv(Map<String, Object> rates) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : rates.entrySet()) {
            sb.append(entry.getKey()).append(",").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }

    private String toJson(Map<String, Object> rates) {
        return rates.entrySet().stream()
                .map(e -> "\"" + e.getKey() + "\":" + e.getValue())
                .collect(Collectors.joining(",", "{", "}"));
    }

}
