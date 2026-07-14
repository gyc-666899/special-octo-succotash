package com.counselor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 2)
public class RateLimitFilter extends OncePerRequestFilter {
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Value("${security.rate-limit.enabled:true}")
    private boolean enabled;

    @Value("${security.rate-limit.capacity:120}")
    private int capacity;

    @Value("${security.rate-limit.refill-per-second:40}")
    private int refillPerSecond;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!enabled || shouldSkip(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String key = clientIp(request);
        Bucket bucket = buckets.computeIfAbsent(key, item -> new Bucket(capacity));
        if (!bucket.tryAcquire(capacity, refillPerSecond)) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"msg\":\"请求过于频繁，请稍后再试\",\"data\":null}");
            return;
        }
        cleanupIfNeeded();
        filterChain.doFilter(request, response);
    }

    private boolean shouldSkip(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return "OPTIONS".equalsIgnoreCase(request.getMethod())
                || uri.contains("/health")
                || uri.contains("/actuator");
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void cleanupIfNeeded() {
        if (buckets.size() < 5000) {
            return;
        }
        long now = System.currentTimeMillis();
        Iterator<Map.Entry<String, Bucket>> iterator = buckets.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Bucket> entry = iterator.next();
            if (now - entry.getValue().lastRefill > 300000) {
                iterator.remove();
            }
        }
    }

    private static class Bucket {
        private double tokens;
        private long lastRefill;

        private Bucket(int capacity) {
            this.tokens = capacity;
            this.lastRefill = System.currentTimeMillis();
        }

        private synchronized boolean tryAcquire(int capacity, int refillPerSecond) {
            long now = System.currentTimeMillis();
            double refill = ((now - lastRefill) / 1000.0) * refillPerSecond;
            tokens = Math.min(capacity, tokens + refill);
            lastRefill = now;
            if (tokens < 1) {
                return false;
            }
            tokens -= 1;
            return true;
        }
    }
}
