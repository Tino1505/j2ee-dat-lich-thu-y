package com.cuncung.platform.infrastructure.config;

import java.math.BigDecimal;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {

  private Shipping shipping = new Shipping();
  private Store store = new Store();
  private Otp otp = new Otp();
  private Upload upload = new Upload();

  @Getter
  @Setter
  public static class Shipping {
    private BigDecimal flatFee = new BigDecimal("30000");
  }

  @Getter
  @Setter
  public static class Store {
    private String branchCode = "CN-BINHTHANH";
    private String branchName = "Cún Cưng Pet Care & Clinic – Cơ sở Bình Thạnh";
    private String branchAddress = "475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM";
    private LocalTime openTime = LocalTime.of(8, 0);
    private LocalTime closeTime = LocalTime.of(20, 0);
    private int lowStockThreshold = 5;
  }

  @Getter
  @Setter
  public static class Otp {
    private int expireMinutes = 5;
    private int maxAttempts = 5;
    private int resendCooldownSeconds = 60;
  }

  @Getter
  @Setter
  public static class Upload {
    private String dir = "uploads";
  }
}
