package stock_price_analyze.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import io.github.bucket4j.ConsumptionProbe;

public class RateLimitServiceTest {
    @Test
    void shouldRejectRequestWhenBucketIsEmpty() {
        RateLimitService rateLimitService = new RateLimitService();
        String ipAddress = "test-client-1";
        // Consume all tokens in the bucket

        //Act+Assert: 10 lần đầu thành công, lần thứ 11 sẽ bị từ chối
        for (int i = 0; i < 10; i++) {
            ConsumptionProbe probe = rateLimitService.consume(ipAddress);
            assertTrue(probe.isConsumed());
        }
        ConsumptionProbe extraProbe = rateLimitService.consume(ipAddress);
        assertTrue(!extraProbe.isConsumed());
    }

    @Test
    void shouldUseSeperateBucketsForDifferentIpAddresses() {
        RateLimitService rateLimitService = new RateLimitService();
        String ipAddress1 = "test-client-1";
        String ipAddress2 = "test-client-2";

        // Act: Consume all tokens of client A
        for (int i = 0; i < 10; i++) {
            ConsumptionProbe probe =
                rateLimitService.consume(ipAddress1);

            assertTrue(probe.isConsumed());
        }

        // Assert: Client A has no tokens left
        ConsumptionProbe extraProbe1 =
            rateLimitService.consume(ipAddress1);

        assertFalse(extraProbe1.isConsumed());

        // Assert: Client B still has its own tokens
        ConsumptionProbe probe2 =
            rateLimitService.consume(ipAddress2);

        assertTrue(probe2.isConsumed());
        assertEquals(9, probe2.getRemainingTokens());
        }
}
