package stock_price_analyze.service;
import java.time.Duration;

import org.springframework.stereotype.Service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
@Service
public class RateLimitService {
    // mỗi địa chỉ IP có 1 bucket riêng để giới hạn số lượng request
    // nếu dùng 1 bucket chung cho tất cả các địa chỉ IP thì tất cả người dùng sẽ tiêu thụ chung một giới hạn.
    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
        .maximumSize(1000)
        .expireAfterAccess(Duration.ofMinutes(10))
        .build();
    public ConsumptionProbe consume(String ipAddress) {
        Bucket bucket = buckets.get(ipAddress, k -> Bucket.builder()
            .addLimit(limit -> limit.capacity(10).refillGreedy(10, Duration.ofMinutes(1)))
            .build());
            /* Tiêu thụ 1 token và trả về ConsumptionProbe */
        return bucket.tryConsumeAndReturnRemaining(1);
    }
    
}
