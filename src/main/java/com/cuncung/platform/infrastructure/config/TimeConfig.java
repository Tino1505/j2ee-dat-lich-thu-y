package com.cuncung.platform.infrastructure.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TimeConfig {

  public static final ZoneId VIETNAM_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

  @Bean
  public Clock systemClock(
      @org.springframework.beans.factory.annotation.Value("${app.clock.fixed:}") String fixed) {
    return fixed.isBlank()
        ? Clock.system(VIETNAM_ZONE)
        : Clock.fixed(java.time.Instant.parse(fixed), VIETNAM_ZONE);
  }
}
