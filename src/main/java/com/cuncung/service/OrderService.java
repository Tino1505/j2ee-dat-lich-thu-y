package com.cuncung.service;

import com.cuncung.config.AppProperties;
import com.cuncung.dto.request.CheckoutRequest;
import com.cuncung.entity.Cart;
import com.cuncung.entity.CartItem;
import com.cuncung.entity.Order;
import com.cuncung.entity.OrderItem;
import com.cuncung.entity.Product;
import com.cuncung.entity.Promotion;
import com.cuncung.entity.PromotionUsage;
import com.cuncung.entity.User;
import com.cuncung.entity.enums.FulfillmentMethod;
import com.cuncung.entity.enums.OrderStatus;
import com.cuncung.entity.enums.PaymentMethod;
import com.cuncung.entity.enums.PaymentStatus;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.OutOfStockException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.OrderRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.PromotionRepository;
import com.cuncung.repository.PromotionUsageRepository;
import com.cuncung.repository.UserRepository;
import com.cuncung.service.PromotionService.AppliedPromotion;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ xử lý Đặt hàng, Trừ tồn kho nguyên tử và Hủy đơn hoàn kho (BR-ORD-01 -> BR-ORD-14).
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionUsageRepository promotionUsageRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final PromotionService promotionService;
    private final ShippingFeeCalculator shippingFeeCalculator;
    private final CodeGenerator codeGenerator;
    private final AppProperties appProperties;
    private final Clock clock;

    @Transactional
    public Order placeOrder(Long customerId, CheckoutRequest request) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản khách hàng."));

        if (!customer.isPhoneVerified()) {
            throw new BusinessException(
                    "Vui lòng xác thực số điện thoại bằng mã OTP trước khi đặt hàng (BR-ACC-03).");
        }

        Cart cart = cartService.getOrCreateCart(customerId);
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BusinessException("Giỏ hàng của bạn đang trống.");
        }

        FulfillmentMethod method = request.getFulfillmentMethod();
        String shippingAddress = null;
        LocalDateTime pickupAt = null;
        PaymentMethod paymentMethod;

        if (method == FulfillmentMethod.DELIVERY) {
            if (request.getShippingAddress() == null || request.getShippingAddress().isBlank()) {
                throw new BusinessException("Vui lòng nhập địa chỉ giao hàng cho đơn Giao tận nơi (DELIVERY).");
            }
            shippingAddress = request.getShippingAddress().trim();
            paymentMethod = PaymentMethod.COD;
        } else if (method == FulfillmentMethod.IN_STORE) {
            if (request.getPickupAt() == null) {
                throw new BusinessException("Vui lòng chọn khung giờ hẹn đến shop nhận hàng (IN_STORE).");
            }
            pickupAt = request.getPickupAt().truncatedTo(ChronoUnit.MINUTES);
            validateInStorePickupSlot(pickupAt);
            paymentMethod = PaymentMethod.PAY_AT_STORE;
        } else {
            throw new BusinessException("Hình thức nhận hàng không hợp lệ.");
        }

        // Trừ kho nguyên tử và tạo danh sách OrderItem snapshot
        BigDecimal subtotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();
            int qty = cartItem.getQuantity();

            int updatedRows = productRepository.decreaseStockIfAvailable(product.getId(), qty);
            if (updatedRows == 0) {
                throw new OutOfStockException(
                        "Sản phẩm '" + product.getName() + "' không đủ số lượng tồn kho.");
            }

            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(qty));
            subtotal = subtotal.add(lineTotal);

            OrderItem oi = new OrderItem();
            oi.setProduct(product);
            oi.setProductName(product.getName());
            oi.setUnitPrice(unitPrice);
            oi.setQuantity(qty);
            oi.setLineTotal(lineTotal);
            orderItems.add(oi);
        }

        // Kiểm tra và tính khuyến mãi
        AppliedPromotion appliedPromo = promotionService.validateAndCalculate(
                request.getPromotionCode(), customerId, subtotal);
        Promotion promotion = appliedPromo.promotion();
        BigDecimal discountAmount = appliedPromo.discountAmount();

        if (promotion != null) {
            int promoUpdated = promotionRepository.incrementUsedCountIfAvailable(promotion.getId());
            if (promoUpdated == 0) {
                throw new BusinessException("Mã khuyến mãi '" + promotion.getCode() + "' vừa hết lượt sử dụng.");
            }
        }

        BigDecimal shippingFee = shippingFeeCalculator.calculateShippingFee(method, shippingAddress);
        BigDecimal totalAmount = subtotal.subtract(discountAmount).add(shippingFee);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO;
        }

        Order order = new Order();
        order.setCode(codeGenerator.generateOrderCode());
        order.setCustomer(customer);
        order.setPromotion(promotion);
        order.setReceiverName(request.getReceiverName().trim());
        order.setReceiverPhone(request.getReceiverPhone().trim());
        order.setFulfillmentMethod(method);
        order.setShippingAddress(shippingAddress);
        order.setPickupAt(pickupAt);
        order.setNote(request.getNote() != null && !request.getNote().isBlank() ? request.getNote().trim() : null);
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setShippingFee(shippingFee);
        order.setTotalAmount(totalAmount);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus(PaymentStatus.UNPAID);
        order.setStatus(OrderStatus.PENDING);

        for (OrderItem oi : orderItems) {
            oi.setOrder(order);
            order.getItems().add(oi);
        }

        Order savedOrder = orderRepository.save(order);

        if (promotion != null) {
            PromotionUsage usage = new PromotionUsage();
            usage.setPromotion(promotion);
            usage.setUser(customer);
            usage.setOrder(savedOrder);
            usage.setDiscountAmount(discountAmount);
            promotionUsageRepository.save(usage);
        }

        cartService.clearCart(cart);
        return savedOrder;
    }

    /**
     * Khách hàng hủy đơn hàng (BR-ORD-05 & BR-ORD-13):
     * - Đơn DELIVERY : Khách chỉ được hủy khi đang ở trạng thái PENDING (chưa qua CONFIRMED/SHIPPING/DELIVERED).
     * - Đơn IN_STORE : Khách được hủy khi đang ở PENDING hoặc CONFIRMED (trước khi COMPLETED).
     * Khi hủy: hoàn trả tồn kho nguyên tử + hoàn lại lượt dùng mã khuyến mãi.
     */
    @Transactional
    public void cancelOrderByCustomer(Long orderId, Long customerId, String cancelReason) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng."));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền thao tác trên đơn hàng này.");
        }

        if (order.getFulfillmentMethod() == FulfillmentMethod.DELIVERY) {
            if (order.getStatus() != OrderStatus.PENDING) {
                throw new BusinessException(
                        "Đơn giao hàng chỉ có thể tự hủy khi đang ở trạng thái 'Chờ xác nhận' (PENDING). "
                                + "Đơn đã được cửa hàng xác nhận hoặc đang giao không thể tự hủy (BR-ORD-05).");
            }
        } else {
            if (order.getStatus() != OrderStatus.PENDING && order.getStatus() != OrderStatus.CONFIRMED) {
                throw new BusinessException(
                        "Đơn hẹn đến shop nhận chỉ có thể hủy trước khi hoàn tất nhận hàng (BR-ORD-13).");
            }
        }

        User customer = userRepository.findById(customerId).orElseThrow();
        restoreStockAndPromotionOnCancel(order, customer, cancelReason);
    }

    @Transactional
    public void restoreStockAndPromotionOnCancel(Order order, User cancelledBy, String cancelReason) {
        for (OrderItem item : order.getItems()) {
            productRepository.increaseStock(item.getProduct().getId(), item.getQuantity());
        }

        if (order.getPromotion() != null) {
            promotionUsageRepository.findByOrder_Id(order.getId()).ifPresent(usage -> {
                promotionUsageRepository.delete(usage);
                promotionRepository.decrementUsedCount(order.getPromotion().getId());
            });
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledBy(cancelledBy);
        order.setCancelledAt(LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS));
        order.setCancelReason(
                cancelReason != null && !cancelReason.isBlank()
                        ? cancelReason.trim()
                        : "Khách hàng yêu cầu hủy đơn");
        orderRepository.save(order);
    }

    /**
     * Admin cập nhật trạng thái đơn hàng theo đúng luồng nghiệp vụ:
     * - Đơn DELIVERY: PENDING -> CONFIRMED -> SHIPPING -> DELIVERED
     * - Đơn IN_STORE: PENDING -> CONFIRMED -> COMPLETED
     */
    @Transactional
    public Order updateStatusByAdmin(Long orderId, OrderStatus targetStatus, User adminUser, String cancelReason) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng #" + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED
                || order.getStatus() == OrderStatus.DELIVERED
                || order.getStatus() == OrderStatus.COMPLETED) {
            throw new BusinessException("Đơn hàng đã kết thúc (" + order.getStatus().getDisplayName() + "), không thể chuyển trạng thái.");
        }

        if (targetStatus == OrderStatus.CANCELLED) {
            restoreStockAndPromotionOnCancel(
                    order,
                    adminUser,
                    cancelReason != null && !cancelReason.isBlank() ? cancelReason : "Quản trị viên hủy đơn hàng");
            return order;
        }

        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        OrderStatus current = order.getStatus();
        if (order.getFulfillmentMethod() == FulfillmentMethod.DELIVERY) {
            if (targetStatus == OrderStatus.COMPLETED) {
                throw new BusinessException("Đơn giao tận nơi (DELIVERY) kết thúc ở trạng thái Đã nhận (DELIVERED).");
            }
            boolean validTransition =
                    (current == OrderStatus.PENDING && targetStatus == OrderStatus.CONFIRMED)
                    || (current == OrderStatus.CONFIRMED && targetStatus == OrderStatus.SHIPPING)
                    || (current == OrderStatus.SHIPPING && targetStatus == OrderStatus.DELIVERED);
            if (!validTransition) {
                throw new BusinessException(
                        "Không thể chuyển đơn Giao hàng từ '" + current.getDisplayName() + "' sang '" + targetStatus.getDisplayName() + "'.");
            }
            if (targetStatus == OrderStatus.DELIVERED) {
                order.setDeliveredAt(now);
                order.setPaymentStatus(PaymentStatus.PAID);
            }
        } else {
            if (targetStatus == OrderStatus.SHIPPING || targetStatus == OrderStatus.DELIVERED) {
                throw new BusinessException("Đơn Hẹn nhận (IN_STORE) không có bước vận chuyển (Đang giao).");
            }
            boolean validTransition =
                    (current == OrderStatus.PENDING && targetStatus == OrderStatus.CONFIRMED)
                    || (current == OrderStatus.CONFIRMED && targetStatus == OrderStatus.COMPLETED);
            if (!validTransition) {
                throw new BusinessException(
                        "Không thể chuyển đơn Hẹn nhận từ '" + current.getDisplayName() + "' sang '" + targetStatus.getDisplayName() + "'.");
            }
            if (targetStatus == OrderStatus.COMPLETED) {
                order.setCompletedAt(now);
                order.setPaymentStatus(PaymentStatus.PAID);
            }
        }

        order.setStatus(targetStatus);
        return orderRepository.save(order);
    }

    /**
     * Kiểm tra khung giờ hẹn đến shop nhận hàng (BR-ORD-10, BR-ORD-12):
     * - Bước 30 phút (:00 hoặc :30)
     * - Cách thời điểm hiện tại ít nhất 30 phút, tối đa 7 ngày tới
     * - Trong giờ mở cửa cửa hàng (08:00 - 20:00)
     */
    private void validateInStorePickupSlot(LocalDateTime pickupAt) {
        int minute = pickupAt.getMinute();
        if ((minute != 0 && minute != 30) || pickupAt.getSecond() != 0) {
            throw new BusinessException("Khung giờ hẹn đến shop phải là bội số 30 phút (ví dụ 09:00, 09:30).");
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (pickupAt.isBefore(now.plusMinutes(30))) {
            throw new BusinessException("Giờ hẹn đến shop nhận hàng phải cách thời điểm hiện tại ít nhất 30 phút.");
        }
        if (pickupAt.toLocalDate().isAfter(now.toLocalDate().plusDays(7))) {
            throw new BusinessException("Chỉ hỗ trợ đặt hẹn đến shop nhận hàng trong vòng 7 ngày tới.");
        }

        LocalTime time = pickupAt.toLocalTime();
        LocalTime openTime = appProperties.getStore().getOpenTime();
        LocalTime closeTime = appProperties.getStore().getCloseTime();
        if (time.isBefore(openTime) || time.isAfter(closeTime)) {
            throw new BusinessException(
                    "Giờ hẹn đến shop phải nằm trong khung giờ mở cửa (" + openTime + " – " + closeTime + ").");
        }
    }

    /**
     * Sinh danh sách các khung giờ hẹn đến shop hợp lệ (bước 30 phút) trong 7 ngày tới.
     */
    public List<LocalDateTime> generateAvailablePickupSlots() {
        List<LocalDateTime> slots = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDateTime earliest = now.plusMinutes(30);

        LocalTime openTime = appProperties.getStore().getOpenTime();
        LocalTime closeTime = appProperties.getStore().getCloseTime();
        LocalDate today = now.toLocalDate();

        for (int d = 0; d <= 7; d++) {
            LocalDate date = today.plusDays(d);
            LocalTime t = openTime;
            while (!t.isAfter(closeTime)) {
                LocalDateTime candidate = LocalDateTime.of(date, t);
                if (!candidate.isBefore(earliest)) {
                    slots.add(candidate);
                }
                t = t.plusMinutes(30);
            }
        }
        return slots;
    }
}

