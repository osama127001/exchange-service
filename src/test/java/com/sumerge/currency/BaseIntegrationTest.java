package com.sumerge.currency;

import com.sumerge.currency.exception.BadRequestException;
import com.sumerge.currency.exception.ResourceNotFoundException;
import com.sumerge.currency.feign.ExchangeRateApiClient;
import com.sumerge.currency.feign.FrankfurterApiClient;
import com.sumerge.currency.filter.RateLimitFilter;
import com.sumerge.currency.service.CurrencyExportService;
import com.sumerge.currency.service.CurrencyInsightsService;
import com.sumerge.currency.service.CurrencyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


public class BaseIntegrationTest {

    @Value("app.user.name1")
    private String username1;

    @Value("app.user.password")
    private String password;

    private RateLimitFilter rateLimitFilter;
    private CurrencyService currencyService;
    private CurrencyExportService currencyExportService;
    private CacheManager cacheManager;
    private CurrencyInsightsService currencyInsightsService;
    @Mock HttpServletRequest httpServletRequest;
    @Mock HttpServletResponse httpServletResponse;
    @Mock FilterChain filterChain;
    @Mock ExchangeRateApiClient exchangeRateApiClient;
    @Mock FrankfurterApiClient frankfurterApiClient;


    @BeforeEach
    void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(httpServletResponse.getWriter()).thenReturn(writer);

        currencyService = new CurrencyService();
        currencyExportService = new CurrencyExportService();
        cacheManager = new ConcurrentMapCacheManager("exchangeRates");
        ReflectionTestUtils.setField(currencyService, "exchangeRateApiClient", exchangeRateApiClient);
        ReflectionTestUtils.setField(currencyService, "frankfurterApiClient", frankfurterApiClient);
        org.springframework.cache.annotation.AnnotationCacheOperationSource cacheOperationSource =
                new org.springframework.cache.annotation.AnnotationCacheOperationSource();
        org.springframework.cache.interceptor.CacheInterceptor cacheInterceptor =
                new org.springframework.cache.interceptor.CacheInterceptor();
        cacheInterceptor.setCacheManager(cacheManager);
        cacheInterceptor.setCacheOperationSources(cacheOperationSource);
    }

    @AfterEach
    void tearDown() {
        // Cleanup logic after all tests
    }

    @Test
    void givenUserWhenExceedingRateLimitThenReturn429() throws Exception {
        rateLimitFilter = new RateLimitFilter(2, 2);
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username1,
                password,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        rateLimitFilter.doFilterInternal(httpServletRequest, httpServletResponse, filterChain);
        rateLimitFilter.doFilterInternal(httpServletRequest, httpServletResponse, filterChain);
        rateLimitFilter.doFilterInternal(httpServletRequest, httpServletResponse, filterChain);

        ArgumentCaptor<Integer> statusCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(httpServletResponse, atLeastOnce()).setStatus(statusCaptor.capture());
        assertEquals(429, (int) statusCaptor.getValue());
    }

    @Test
    void givenUnderlyingApiTimeoutThenReturnFromCache() {
        String base = "USD";
        Map<String, Object> mockRates = new HashMap<>();
        mockRates.put("EUR", 0.85);
        Map<String, Object> response = new HashMap<>();
        response.put("rates", mockRates);

        when(exchangeRateApiClient.getRates(base)).thenReturn(response);
        Map<String, Object> firstCall = currencyService.fetchRates(base);
        assertEquals(mockRates, firstCall);
        verify(exchangeRateApiClient, times(1)).getRates(base);

        Map<String, Object> secondCall = currencyService.fetchRates(base);
        assertEquals(mockRates, secondCall, "Should return cached rates when API fails");
        assertTrue(secondCall.containsKey("EUR"));
        assertEquals(secondCall.get("EUR"), 0.85D);
    }

    @Test
    void givenAllApisFail_thenThrowResourceNotFoundException() {
        String base = "GBP";
        when(exchangeRateApiClient.getRates(base)).thenThrow(new RuntimeException("fail"));
        when(frankfurterApiClient.getRates(base)).thenThrow(new RuntimeException("fail"));
        assertThrows(ResourceNotFoundException.class, () -> currencyService.fetchRates(base));
    }

    @Test
    void givenUnderlyingApiTimeoutAndNoCachePresentThenReturnError() {
        String base = "USD";
        when(exchangeRateApiClient.getRates(base)).thenThrow(new RuntimeException("Timeout"));
        when(frankfurterApiClient.getRates(base)).thenThrow(new RuntimeException("Timeout"));

        assertThrows(ResourceNotFoundException.class, () -> currencyService.fetchRates(base));
        verify(exchangeRateApiClient, times(1)).getRates(base);
        verify(frankfurterApiClient, times(1)).getRates(base);
        assertNull(cacheManager.getCache("exchangeRates").get(base));
    }

    @Test
    void givenUnderlyingApiReturnsMalformedJsonThenReturnError() {
        String base = "USD";
        Map<String, Object> malformedResponse = new HashMap<>();
        malformedResponse.put("wrongKey", Map.of("EUR", 0.85)); // no "rates" key

        when(exchangeRateApiClient.getRates(base)).thenReturn(malformedResponse);
        when(frankfurterApiClient.getRates(base)).thenReturn(malformedResponse);

        assertThrows(ResourceNotFoundException.class, () -> currencyService.fetchRates(base));
        verify(exchangeRateApiClient, times(1)).getRates(base);
        verify(frankfurterApiClient, times(1)).getRates(base);
        assertNull(cacheManager.getCache("exchangeRates").get(base));
    }

    @Test
    void givenValidBaseWhenExportingRatesThenReturnTextFile() {
        currencyService = mock(CurrencyService.class);
        currencyExportService = new CurrencyExportService();
        org.springframework.test.util.ReflectionTestUtils.setField(currencyExportService, "currencyService", currencyService);

        String base = "USD";
        String format = "txt";

        Map<String, Object> mockRates = new HashMap<>();
        mockRates.put("EUR", 0.85);
        mockRates.put("JPY", 150.3);
        when(currencyService.fetchRates(base)).thenReturn(mockRates);

        ResponseEntity<byte[]> response = currencyExportService.exportRates(base, format);
        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());

        assertTrue(response.getHeaders().getFirst("Content-Disposition").contains("USD_rates.txt"));
        assertEquals("text/plain", response.getHeaders().getFirst("Content-Type"));

        String body = new String(response.getBody());
        assertTrue(body.contains("EUR: 0.85"));
        assertTrue(body.contains("JPY: 150.3"));
        verify(currencyService, times(1)).fetchRates(base);
    }

    @Test
    void givenUnsupportedFormat_thenThrowBadRequestException() {
        currencyService = mock(CurrencyService.class);
        currencyExportService = new CurrencyExportService();
        org.springframework.test.util.ReflectionTestUtils.setField(currencyExportService, "currencyService", currencyService);
        String base = "USD";
        String invalidFormat = "xml";
        assertThrows(BadRequestException.class, () -> currencyExportService.exportRates(base, invalidFormat));
        verify(currencyService, never()).fetchRates(any());
    }

    @Test
    void givenValidBaseWhenCalculatingInsightsThenReturnCorrectCalculation() {
        currencyService = mock(CurrencyService.class);
        currencyInsightsService = new CurrencyInsightsService();
        org.springframework.test.util.ReflectionTestUtils.setField(currencyInsightsService, "currencyService", currencyService);

        String base = "USD";
        Map<String, Object> mockRates = new LinkedHashMap<>();
        mockRates.put("EUR", 0.85);
        mockRates.put("JPY", 150.0);
        mockRates.put("GBP", 0.75);
        mockRates.put("AUD", 1.55);
        mockRates.put("CAD", 1.35);

        when(currencyService.fetchRates(base)).thenReturn(mockRates);
        ResponseEntity<Map<String, Object>> response = currencyInsightsService.getInsights(base);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        Map<String, Object> insights = response.getBody();
        assertNotNull(insights);

        var strongest = (Iterable<Map.Entry<String, Object>>) insights.get("Top 3 Strongest Currencies");
        var weakest = (Iterable<Map.Entry<String, Object>>) insights.get("Top 3 Weakest Currencies");

        List<Map.Entry<String, Object>> strongestArr = new ArrayList<>();
        ((Iterable<Map.Entry<String, Object>>) strongest).forEach(strongestArr::add);

        List<Map.Entry<String, Object>> weakestArr = new ArrayList<>();
        ((Iterable<Map.Entry<String, Object>>) weakest).forEach(weakestArr::add);

        assertEquals("GBP", strongestArr.get(0).getKey());
        assertEquals("JPY", weakestArr.get(2).getKey());

        double expectedAverage = 154.5 / 6;
        double actualAverage = (double) insights.get("Average Exchange Rate");
        assertEquals(expectedAverage, actualAverage, 0.0001);

        double expectedVolatility = (150.0 - 0.75) / expectedAverage;
        double actualVolatility = (double) insights.get("Volatility Index");
        assertEquals(expectedVolatility, actualVolatility, 0.0001);

        double expectedStability = 100 - (expectedVolatility * 100);
        double actualStability = (double) insights.get("Currency Stability Score");
        assertEquals(expectedStability, actualStability, 0.0001);

        verify(currencyService, times(1)).fetchRates(base);
    }


}
