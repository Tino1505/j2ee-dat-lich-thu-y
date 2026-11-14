package com.cuncung.service;

import com.cuncung.entity.Cart;
import com.cuncung.entity.CartItem;
import com.cuncung.entity.Product;
import com.cuncung.entity.User;
import com.cuncung.exception.AccessDeniedBusinessException;
import com.cuncung.exception.BusinessException;
import com.cuncung.exception.OutOfStockException;
import com.cuncung.exception.ResourceNotFoundException;
import com.cuncung.repository.CartItemRepository;
import com.cuncung.repository.CartRepository;
import com.cuncung.repository.ProductRepository;
import com.cuncung.repository.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dịch vụ quản lý Giỏ hàng của Khách hàng (1-1 với tài khoản).
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Transactional
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUser_Id(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    @Transactional
    public void addToCart(Long userId, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng thêm vào giỏ phải lớn hơn 0.");
        }

        Product product = productRepository.findById(productId)
                .filter(Product::isVisible)
                .orElseThrow(() -> new ResourceNotFoundException("Sản phẩm không tồn tại hoặc đã ngừng kinh doanh."));

        if (product.getStockQuantity() <= 0) {
            throw new OutOfStockException("Sản phẩm '" + product.getName() + "' hiện đã hết hàng.");
        }

        Cart cart = getOrCreateCart(userId);
        Optional<CartItem> existingOpt = cartItemRepository.findByCart_IdAndProduct_Id(cart.getId(), productId);

        int newQuantity = existingOpt.map(item -> item.getQuantity() + quantity).orElse(quantity);
        if (newQuantity > product.getStockQuantity()) {
            throw new OutOfStockException(
                    "Số lượng vượt quá tồn kho hiện có (" + product.getStockQuantity() + ") của '" + product.getName() + "'.");
        }

        if (existingOpt.isPresent()) {
            CartItem item = existingOpt.get();
            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(newQuantity);
            cart.getItems().add(item);
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void updateItemQuantity(Long userId, Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dòng sản phẩm trong giỏ hàng."));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền chỉnh sửa giỏ hàng này.");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return;
        }

        Product product = item.getProduct();
        if (quantity > product.getStockQuantity()) {
            throw new OutOfStockException(
                    "Sản phẩm '" + product.getName() + "' chỉ còn " + product.getStockQuantity() + " trong kho.");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    @Transactional
    public void removeItem(Long userId, Long cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy dòng sản phẩm trong giỏ hàng."));

        if (!item.getCart().getUser().getId().equals(userId)) {
            throw new AccessDeniedBusinessException("Bạn không có quyền xóa sản phẩm trong giỏ hàng này.");
        }
        cartItemRepository.delete(item);
    }

    @Transactional
    public void clearCart(Cart cart) {
        cart.getItems().clear();
        cartItemRepository.deleteByCart_Id(cart.getId());
    }

    public BigDecimal calculateSubtotal(Cart cart) {
        if (cart == null || cart.getItems() == null) {
            return BigDecimal.ZERO;
        }
        return cart.getItems().stream()
                .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

