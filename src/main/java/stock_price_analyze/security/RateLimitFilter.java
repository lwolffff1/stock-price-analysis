package stock_price_analyze.security;

import java.io.IOException;


import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import stock_price_analyze.service.RateLimitService;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class RateLimitFilter extends OncePerRequestFilter {
    private final RateLimitService rateLimitService;
    public RateLimitFilter(RateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }
    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) throws ServletException {

        return !request.getMethod().equalsIgnoreCase("GET")
            || !request.getRequestURI().startsWith(
                request.getContextPath() + "/api/stocks/external-"
        );
    }
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String ipAddress = request.getRemoteAddr();
        ConsumptionProbe probe = rateLimitService.consume(ipAddress);
        if (probe.isConsumed()) {
            response.addHeader("X-Rate-Limit-Remaining", String.valueOf(probe.getRemainingTokens()));
            filterChain.doFilter(request, response);
            return;
        } 
        long retryAfterSeconds = Math.max(
            1,
            (long) Math.ceil(
                probe.getNanosToWaitForRefill() / 1_000_000_000.0
            )
        );
        response.setStatus(429);
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.getWriter().write("""
            {   "type":"about:blank",
               "title": "Too Many Requests",
                
                "status": 429,
                
                "detail": "Rate limit exceeded. Please try again later.",
                "retryAfterSeconds": %d
            }
        """.formatted(retryAfterSeconds));
        
    }
}
