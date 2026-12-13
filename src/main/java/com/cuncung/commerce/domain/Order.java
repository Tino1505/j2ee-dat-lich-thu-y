package com.cuncung.commerce.domain;

import com.cuncung.billing.domain.PaymentStatus;
import com.cuncung.identity.domain.User;
import com.cuncung.platform.domain.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Nationalized;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class Order extends BaseEntity {
  @jakarta.persistence.Version
  @Column(name = "version", nullable = false)
  private long version;

  @Column(name = "code", nullable = false, unique = true, length = 30)
  private String code;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "customer_id", nullable = false)
  private User customer;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "promotion_id")
  private Promotion promotion;

  @Nationalized
  @Column(name = "receiver_name", nullable = false, length = 100)
  private String receiverName;

  @Column(name = "receiver_phone", nullable = false, length = 15)
  private String receiverPhone;

  @Enumerated(EnumType.STRING)
  @Column(name = "fulfillment_method", nullable = false, length = 20)
  private FulfillmentMethod fulfillmentMethod;

  @Nationalized
  @Column(name = "shipping_address", length = 255)
  private String shippingAddress;

  @Column(name = "pickup_at")
  private LocalDateTime pickupAt;

  @Nationalized
  @Column(name = "note", length = 500)
  private String note;

  @Column(name = "subtotal", nullable = false, precision = 18, scale = 2)
  private BigDecimal subtotal;

  @Column(name = "discount_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal discountAmount = BigDecimal.ZERO;

  @Column(name = "shipping_fee", nullable = false, precision = 18, scale = 2)
  private BigDecimal shippingFee = BigDecimal.ZERO;

  @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
  private BigDecimal totalAmount;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_method", nullable = false, length = 20)
  private PaymentMethod paymentMethod;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_status", nullable = false, length = 20)
  private PaymentStatus paymentStatus;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false, length = 20)
  private OrderStatus status;

  @Nationalized
  @Column(name = "cancel_reason", length = 255)
  private String cancelReason;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "cancelled_by")
  private User cancelledBy;

  @Column(name = "paid_at")
  private LocalDateTime paidAt;

  @Column(name = "refunded_at")
  private LocalDateTime refundedAt;

  @Nationalized
  @Column(name = "refund_reason", length = 255)
  private String refundReason;

  @Column(name = "confirmed_at")
  private LocalDateTime confirmedAt;

  @Column(name = "shipped_at")
  private LocalDateTime shippedAt;

  @Column(name = "delivered_at")
  private LocalDateTime deliveredAt;

  @Column(name = "completed_at")
  private LocalDateTime completedAt;

  @Column(name = "cancelled_at")
  private LocalDateTime cancelledAt;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();
}
