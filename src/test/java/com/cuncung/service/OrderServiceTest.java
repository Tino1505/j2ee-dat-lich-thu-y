package com.cuncung.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cuncung.config.AppProperties;
import com.cuncung.dto.request.CheckoutRequest;
import com.cuncung.entity.Cart;
import com.cuncung.entity.CartItem;
import com.cuncung.entity.Order;
import com.cuncung.entity.OrderItem;
import com.cuncung.entity.Product;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.entity.enums.OrderStatus;
import com.cuncung.entity.enums.PaymentMethod;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.OutOfStockException;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.PromotionUsageRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.PromotionService.AppliedPromotion;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private PromotionRepository promotionRepository;
    @Mock
    private PromotionUsageRepository promotionUsageRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CartService cartService;
    @Mock
    private PromotionService promotionService;

    private Clock fixedClock;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-11-14T03:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh")); // 10:00 VN
        AppProperties appProperties = new AppProperties();
        appProperties.getShipping().setFlatFee(new BigDecimal("30000"));
        appProperties.getStore().setOpenTime(LocalTime.of(8, 0));
        appProperties.getStore().setCloseTime(LocalTime.of(20, 0));

        ShippingFeeCalculator shippingFeeCalculator = new ShippingFeeCalculator(appProperties);
        CodeGenerator codeGenerator = new CodeGenerator(fixedClock);

        orderService = new OrderService(
                orderRepository,
                productRepository,
                promotionRepository,
                promotionUsageRepository,
                userRepository,
                cartService,
                promotionService,
                shippingFeeCalculator,
                codeGenerator,
                appProperties,
                fixedClock);
    }

    @Test
    @DisplayName("Đặt đơn DELIVERY (COD): tính phí ship 30.000 đ, trừ kho và xóa giỏ hàng")
    void placeDeliveryOrderSuccess() {
        User customer = verifiedCustomer(4L);
        Cart cart = sampleCart(customer, 5L, "385000", 2);

        when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
        when(cartService.getOrCreateCart(4L)).thenReturn(cart);
        when(productRepository.decreaseStockIfAvailable(5L, 2)).thenReturn(1);
        when(promotionService.validateAndCalculate(null, 4L, new BigDecimal("770000")))
                .thenReturn(new AppliedPromotion(null, BigDecimal.ZERO));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CheckoutRequest req = new CheckoutRequest();
        req.setReceiverName("Lê Hoàng Nam");
        req.setReceiverPhone("0901234567");
        req.setFulfillmentMethod(FulfillmentMethod.DELIVERY);
        req.setShippingAddress("475A Điện Biên Phủ, Bình Thạnh");

        Order saved = orderService.placeOrder(4L, req);

        assertThat(saved.getFulfillmentMethod()).isEqualTo(FulfillmentMethod.DELIVERY);
        assertThat(saved.getPaymentMethod()).isEqualTo(PaymentMethod.COD);
        assertThat(saved.getSubtotal()).isEqualByComparingTo("770000");
        assertThat(saved.getShippingFee()).isEqualByComparingTo("30000");
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("800000");
        assertThat(saved.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(cartService).clearCart(cart);
    }

    @Test
    @DisplayName("Đặt đơn IN_STORE (Hẹn đến shop nhận): phí ship = 0 đ, thanh toán tại quầy")
    void placeInStoreOrderSuccess() {
        User customer = verifiedCustomer(4L);
        Cart cart = sampleCart(customer, 5L, "385000", 1);

        when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
        when(cartService.getOrCreateCart(4L)).thenReturn(cart);
        when(productRepository.decreaseStockIfAvailable(5L, 1)).thenReturn(1);
        when(promotionService.validateAndCalculate(null, 4L, new BigDecimal("385000")))
                .thenReturn(new AppliedPromotion(null, BigDecimal.ZERO));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CheckoutRequest req = new CheckoutRequest();
        req.setReceiverName("Lê Hoàng Nam");
        req.setReceiverPhone("0901234567");
        req.setFulfillmentMethod(FulfillmentMethod.IN_STORE);
        req.setPickupAt(LocalDateTime.now(fixedClock).plusDays(1).withHour(14).withMinute(30).withSecond(0));

        Order saved = orderService.placeOrder(4L, req);

        assertThat(saved.getFulfillmentMethod()).isEqualTo(FulfillmentMethod.IN_STORE);
        assertThat(saved.getPaymentMethod()).isEqualTo(PaymentMethod.PAY_AT_STORE);
        assertThat(saved.getShippingFee()).isEqualByComparingTo("0");
        assertThat(saved.getTotalAmount()).isEqualByComparingTo("385000");
    }

    @Test
    @DisplayName("Đặt hàng thất bại khi sản phẩm hết tồn kho (OutOfStockException)")
    void placeOrderThrowsOutOfStockWhenAtomicUpdateReturnsZero() {
        User customer = verifiedCustomer(4L);
        Cart cart = sampleCart(customer, 5L, "385000", 5);

        when(userRepository.findById(4L)).thenReturn(Optional.of(customer));
        when(cartService.getOrCreateCart(4L)).thenReturn(cart);
        when(productRepository.decreaseStockIfAvailable(5L, 5)).thenReturn(0);

        CheckoutRequest req = new CheckoutRequest();
        req.setReceiverName("Lê Hoàng Nam");
        req.setReceiverPhone("0901234567");
        req.setFulfillmentMethod(FulfillmentMethod.DELIVERY);
        req.setShippingAddress("475A Điện Biên Phủ");

        assertThatThrownBy(() -> orderService.placeOrder(4L, req))
                .isInstanceOf(OutOfStockException.class);
    }

    @Test
    @DisplayName("Chặn khách hàng hủy đơn DELIVERY khi đơn đã sang trạng thái Đang giao (BR-ORD-05)")
    void blockCustomerCancelWhenDeliveryOrderIsShipping() {
        User customer = verifiedCustomer(4L);
        Order order = new Order();
        order.setId(10L);
        order.setCustomer(customer);
        order.setFulfillmentMethod(FulfillmentMethod.DELIVERY);
        order.setStatus(OrderStatus.SHIPPING);

        when(orderRepository.findWithDetailsById(10L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrderByCustomer(10L, 4L, "Đổi ý"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("BR-ORD-05");
    }

    @Test
    @DisplayName("Cho phép khách hủy đơn IN_STORE ở trạng thái CONFIRMED và hoàn trả tồn kho (BR-ORD-13)")
    void allowCustomerCancelConfirmedInStoreOrderAndRestoreStock() {
        User customer = verifiedCustomer(4L);
        Product product = new Product();
        product.setId(5L);
        product.setName("Hạt Royal Canin");

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setQuantity(3);

        Order order = new Order();
        order.setId(11L);
        order.setCustomer(customer);
        order.setFulfillmentMethod(FulfillmentMethod.IN_STORE);
        order.setStatus(OrderStatus.CONFIRMED);
        order.getItems().add(item);

        when(orderRepository.findWithDetailsById(11L)).thenReturn(Optional.of(order));
        when(userRepository.findById(4L)).thenReturn(Optional.of(customer));

        orderService.cancelOrderByCustomer(11L, 4L, "Bận việc không ghé được");

        verify(productRepository).increaseStock(5L, 3);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    private User verifiedCustomer(Long id) {
        User u = new User();
        u.setId(id);
        u.setEmail("khach1@cuncung.vn");
        u.setFullName("Lê Hoàng Nam");
        u.setPhone("0901234567");
        u.setPhoneVerified(true);
        return u;
    }

    private Cart sampleCart(User owner, Long productId, String price, int qty) {
        Product p = new Product();
        p.setId(productId);
        p.setName("Hạt Royal Canin");
        p.setPrice(new BigDecimal(price));
        p.setStockQuantity(20);
        p.setVisible(true);

        Cart cart = new Cart();
        cart.setId(1L);
        cart.setUser(owner);

        CartItem ci = new CartItem();
        ci.setCart(cart);
        ci.setProduct(p);
        ci.setQuantity(qty);
        cart.getItems().add(ci);
        return cart;
    }
}

