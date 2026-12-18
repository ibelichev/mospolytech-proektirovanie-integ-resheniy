package com.ib.smurf_desk_2;

import com.giffing.bucket4j.spring.boot.starter.filter.servlet.ServletRateLimitFilter;
import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServlet;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@AutoConfigureMockMvc
class RateLimitTest {
    @Autowired
    private ApplicationContext context;

    @Test
    void limitsLoginAttemptsAndReturnsHeaders() throws Exception {
        Filter[] filters = context.getBeansOfType(ServletRateLimitFilter.class).values().toArray(Filter[]::new);
        assertEquals(3, filters.length);
        for (int i = 0; i < 11; i++) {
            var request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
            request.setServletPath("/api/v1/auth/login");
            request.setRemoteAddr("192.0.2.23");
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain(new HttpServlet() {
                @Override
                protected void doPost(jakarta.servlet.http.HttpServletRequest req,
                                      jakarta.servlet.http.HttpServletResponse res) {
                }
            }, filters);
            chain.doFilter(request, response);
            if (i < 10) {
                assertEquals(200, response.getStatus());
                assertNotNull(response.getHeader("X-Rate-Limit-Remaining"));
            } else {
                assertEquals(429, response.getStatus());
                assertNotNull(response.getHeader("X-Rate-Limit-Retry-After-Seconds"));
            }
        }
    }
}
