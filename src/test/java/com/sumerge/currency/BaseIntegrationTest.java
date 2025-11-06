package com.sumerge.currency;

import com.sumerge.currency.filter.RateLimitFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@TestInstance(TestInstance.Lifecycle.PER_CLASS)
//@ActiveProfiles("test")
//@TestPropertySource(locations = "classpath:application-test.properties")
public class BaseIntegrationTest {

    @Value("app.user.name1")
    private String username1;

    @Value("app.user.password")
    private String password;

    private RateLimitFilter rateLimitFilter;
    @Mock HttpServletRequest httpServletRequest;
    @Mock HttpServletResponse httpServletResponse;
    @Mock FilterChain filterChain;


    @BeforeEach
    void setUp() throws IOException {
        MockitoAnnotations.openMocks(this);
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(httpServletResponse.getWriter()).thenReturn(writer);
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

    void givenUnderlyingApiTimeoutThenReturnFromCache() {

    }

    void givenUnderlyingApiTimeoutAndNoCachePresentThenReturnError() {
    }

    void givenUnderlyingApiReturnsMalformedJsonThenReturnError() {
    }

    void givenValidBaseWhenExportingRatesThenReturnTextFile() {
    }

    void givenValidBaseWhenCalculatingInsightsThenReturnCorrectCalculation() {
    }

}
