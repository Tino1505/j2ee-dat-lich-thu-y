package com.cuncung.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình đồng hồ hệ thống (Clock) theo múi giờ Việt Nam (Asia/Ho_Chi_Minh).
 * Giúp các Service kiểm tra giờ đặt lịch / hạn mã khuyến mãi chính xác và dễ viết Unit Test.
 */
@Configuration
public class TimeConfig {

    public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Bean
    public Clock systemClock() {
        return Clock.system(VIETNAM_ZONE);
    }
}

