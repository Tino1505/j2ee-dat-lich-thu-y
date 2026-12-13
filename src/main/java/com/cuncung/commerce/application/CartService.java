package com.cuncung.commerce.application;

import com.cuncung.commerce.domain.Cart;
import com.cuncung.commerce.domain.CartItem;
import com.cuncung.commerce.domain.Product;
import com.cuncung.commerce.infrastructure.persistence.CartItemRepository;
import com.cuncung.commerce.infrastructure.persistence.CartRepository;
import com.cuncung.commerce.infrastructure.persistence.ProductRepository;
import com.cuncung.identity.domain.User;
import com.cuncung.identity.infrastructure.persistence.UserRepository;
import com.cuncung.platform.error.AccessDeniedBusinessException;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.error.OutOfStockException;
import com.cuncung.platform.error.ResourceNotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

  private final CartRepository cartRepository;
  private final CartItemRepository cartItemRepository;
  private final ProductRepository productRepository;
  private final UserRepository userRepository;

  @Transactional
  public Cart getOrCreateCart(Long userId) {
    userRepository
        .findByIdForUpdate(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
    return cartRepository
        .findByUser_Id(userId)
        .orElseGet(
            () -> {
              User user =
                  userRepository
                      .findById(userId)
                      .orElseThrow(
                          () -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
              Cart cart = new Cart();
              cart.setUser(user);
              return cartRepository.save(cart);
            });
  }

  @Transactional
  public void addToCart(Long userId, Long productId, int quantity) {
    userRepository
        .findByIdForUpdate(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
    if (quantity <= 0) {
      throw new BusinessException("Số lượng thêm vào giỏ phải lớn hơn 0.");
    }

    Product product =
        productRepository
            .findById(productId)
            .filter(Product::isVisible)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "Sản phẩm không tồn tại hoặc đã ngừng kinh doanh."));

    if (product.getStockQuantity() <= 0) {
      throw new OutOfStockException("Sản phẩm '" + product.getName() + "' hiện đã hết hàng.");
    }

    Cart cart = getOrCreateCart(userId);
    Optional<CartItem> existingOpt =
        cartItemRepository.findByCart_IdAndProduct_Id(cart.getId(), productId);

    int newQuantity = existingOpt.map(item -> item.getQuantity() + quantity).orElse(quantity);
    if (newQuantity > product.getStockQuantity()) {
      throw new OutOfStockException(
          "Số lượng vượt quá tồn kho hiện có ("
              + product.getStockQuantity()
              + ") của '"
              + product.getName()
              + "'.");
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
    userRepository
        .findByIdForUpdate(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
    CartItem item =
        cartItemRepository
            .findById(cartItemId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException("Không tìm thấy dòng sản phẩm trong giỏ hàng."));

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
          "Sản phẩm '"
              + product.getName()
              + "' chỉ còn "
              + product.getStockQuantity()
              + " trong kho.");
    }

    item.setQuantity(quantity);
    cartItemRepository.save(item);
  }

  @Transactional
  public void removeItem(Long userId, Long cartItemId) {
    userRepository
        .findByIdForUpdate(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng."));
    CartItem item =
        cartItemRepository
            .findById(cartItemId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException("Không tìm thấy dòng sản phẩm trong giỏ hàng."));

    if (!item.getCart().getUser().getId().equals(userId)) {
      throw new AccessDeniedBusinessException(
          "Bạn không có quyền xóa sản phẩm trong giỏ hàng này.");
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
