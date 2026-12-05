package com.cuncung.config;

import java.math.BigDecimal;
import java.time.LocalTime;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình nghiệp vụ đọc từ application.properties (tiền tố app.*).
 */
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
        /** Phí giao hàng cố định cho đơn DELIVERY (mặc định 30.000 VND). */
        private BigDecimal flatFee = new BigDecimal("30000");
    }

    @Getter
    @Setter
    public static class Store {
        /** Mã cơ sở mặc định (kiến trúc mở rộng cho nhiều chi nhánh trong tương lai). */
        private String branchCode = "CN-BINHTHANH";
        /** Tên cơ sở mặc định hiển thị trên trang đặt lịch và trang xác nhận. */
        private String branchName = "Cún Cưng Pet Care & Clinic – Cơ sở Bình Thạnh";
        /** Địa chỉ cơ sở mặc định. */
        private String branchAddress = "475A Điện Biên Phủ, Phường 25, Quận Bình Thạnh, TP.HCM";
        /** Giờ mở cửa nhận đơn IN_STORE (mặc định 08:00). */
        private LocalTime openTime = LocalTime.of(8, 0);
        /** Giờ đóng cửa nhận đơn IN_STORE (mặc định 20:00). */
        private LocalTime closeTime = LocalTime.of(20, 0);
        /** Cảnh báo tồn kho thấp khi stock_quantity <= lowStockThreshold. */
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

