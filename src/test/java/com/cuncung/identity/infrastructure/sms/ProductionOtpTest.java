package com.cuncung.identity.infrastructure.sms;

import static org.assertj.core.api.Assertions.*;

import com.cuncung.identity.application.SmsSender;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ProductionOtpTest {
  @Test
  void productionCannotUseTheDemoSenderOrStartPaidSms() {
    new ApplicationContextRunner()
        .withInitializer(c -> c.getEnvironment().setActiveProfiles("prod"))
        .withUserConfiguration(LogSmsSender.class, DisabledSmsSender.class)
        .run(
            context -> {
              assertThat(context).hasSingleBean(SmsSender.class);
              assertThat(context.getBean(SmsSender.class)).isInstanceOf(DisabledSmsSender.class);
              assertThatThrownBy(
                      () -> context.getBean(SmsSender.class).sendOtp("0901234567", "123456"))
                  .hasMessageContaining("tại quầy");
              assertThat(context.getBean(SmsSender.class).getLastSentOtpForDemo("0901234567"))
                  .isEmpty();
            });
  }
}
