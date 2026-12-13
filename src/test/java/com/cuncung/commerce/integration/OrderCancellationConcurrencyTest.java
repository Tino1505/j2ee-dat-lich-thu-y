package com.cuncung.commerce.integration;

import static org.assertj.core.api.Assertions.*;

import com.cuncung.billing.application.*;
import com.cuncung.billing.domain.*;
import com.cuncung.billing.infrastructure.persistence.*;
import com.cuncung.clinical.application.*;
import com.cuncung.clinical.domain.*;
import com.cuncung.clinical.infrastructure.persistence.*;
import com.cuncung.commerce.application.*;
import com.cuncung.commerce.domain.*;
import com.cuncung.commerce.infrastructure.persistence.*;
import com.cuncung.customer.application.*;
import com.cuncung.customer.domain.*;
import com.cuncung.customer.infrastructure.persistence.*;
import com.cuncung.identity.application.*;
import com.cuncung.identity.domain.*;
import com.cuncung.identity.infrastructure.persistence.*;
import com.cuncung.operations.application.*;
import com.cuncung.platform.application.*;
import com.cuncung.platform.domain.*;
import com.cuncung.platform.error.BusinessException;
import com.cuncung.platform.infrastructure.persistence.*;
import com.cuncung.reporting.application.*;
import com.cuncung.scheduling.application.*;
import com.cuncung.scheduling.domain.*;
import com.cuncung.scheduling.infrastructure.persistence.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class OrderCancellationConcurrencyTest {
  @Autowired OrderRepository orders;
  @Autowired ProductRepository products;
  @Autowired UserRepository users;
  @Autowired OrderService service;
  @Autowired TransactionTemplate tx;

  @Test
  void concurrentCancellationRestoresInventoryExactlyOnce() throws Exception {
    Long[] ids =
        tx.execute(
            status -> {
              User customer = users.findByEmailIgnoreCase("khach4@cuncung.vn").orElseThrow();
              Product product =
                  products.findAll().stream()
                      .filter(p -> p.getProductType() == ProductType.GOODS)
                      .findFirst()
                      .orElseThrow();
              Order order = new Order();
              order.setCode("ORD-TEST-" + UUID.randomUUID().toString().substring(0, 12));
              order.setCustomer(customer);
              order.setReceiverName("Khách kiểm thử");
              order.setReceiverPhone("0902000004");
              order.setFulfillmentMethod(FulfillmentMethod.IN_STORE);
              order.setSubtotal(product.getPrice());
              order.setTotalAmount(product.getPrice());
              order.setPaymentMethod(PaymentMethod.PAY_AT_STORE);
              order.setPaymentStatus(PaymentStatus.UNPAID);
              order.setStatus(OrderStatus.PENDING);
              OrderItem item = new OrderItem();
              item.setOrder(order);
              item.setProduct(product);
              item.setProductName(product.getName());
              item.setUnitPrice(product.getPrice());
              item.setQuantity(1);
              item.setLineTotal(product.getPrice());
              order.getItems().add(item);
              orders.saveAndFlush(order);
              return new Long[] {
                order.getId(),
                customer.getId(),
                product.getId(),
                product.getStockQuantity().longValue()
              };
            });
    CountDownLatch ready = new CountDownLatch(2), go = new CountDownLatch(1);
    AtomicInteger success = new AtomicInteger(), rejected = new AtomicInteger();
    List<Throwable> unexpected = new CopyOnWriteArrayList<>();
    try (var pool = Executors.newFixedThreadPool(2)) {
      List<Future<?>> tasks = new ArrayList<>();
      for (int i = 0; i < 2; i++)
        tasks.add(
            pool.submit(
                () -> {
                  ready.countDown();
                  try {
                    go.await();
                    service.cancelOrderByCustomer(ids[0], ids[1], "Khách đổi kế hoạch");
                    success.incrementAndGet();
                  } catch (BusinessException ex) {
                    rejected.incrementAndGet();
                  } catch (Throwable ex) {
                    unexpected.add(ex);
                  }
                }));
      assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
      go.countDown();
      for (var task : tasks) task.get(10, TimeUnit.SECONDS);
    }
    try {
      assertThat(unexpected).isEmpty();
      assertThat(success.get()).isEqualTo(1);
      assertThat(rejected.get()).isEqualTo(1);
      assertThat(products.findById(ids[2]).orElseThrow().getStockQuantity())
          .isEqualTo(ids[3].intValue() + 1);
    } finally {
      tx.executeWithoutResult(
          s -> {
            orders.deleteById(ids[0]);
            products.decreaseStockIfAvailable(ids[2], 1);
          });
    }
  }
}
