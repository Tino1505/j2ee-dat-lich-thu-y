package com.cuncung.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.cuncung.entity.Category;
import com.cuncung.entity.Product;
import com.cuncung.entity.enums.ProductType;
import com.cuncung.repository.CategoryRepository;
import com.cuncung.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Kiểm thử tích hợp đa luồng (Concurrency Integration Test) cho Trừ tồn kho nguyên tử (Atomic UPDATE).
 * Khi sản phẩm chỉ còn stock_quantity = 2 và 5 luồng đồng thời mua mỗi luồng 1 sản phẩm:
 * Chỉ đúng 2 luồng trừ kho thành công (trả về 1), 3 luồng còn lại thất bại (trả về 0), tồn kho cuối = 0.
 */
@SpringBootTest
class StockConcurrencyTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    @DisplayName("Trừ tồn kho nguyên tử: 5 luồng mua sản phẩm tồn kho = 2 -> đúng 2 thành công, tồn kho = 0")
    void atomicStockDecrementPreventsOverselling() throws InterruptedException {
        Category goodsCategory = categoryRepository
                .findByProductTypeAndActiveTrueOrderByNameAsc(ProductType.GOODS)
                .get(0);

        String uniqueSuffix = String.valueOf(System.nanoTime());
        Product temp = new Product();
        temp.setCategory(goodsCategory);
        temp.setProductType(ProductType.GOODS);
        temp.setSku("TEST-STK-" + uniqueSuffix.substring(Math.max(0, uniqueSuffix.length() - 6)));
        temp.setName("Sản phẩm Test Tồn Kho Đồng Thời");
        temp.setSlug("test-stock-" + uniqueSuffix);
        temp.setPrice(new BigDecimal("100000"));
        temp.setStockQuantity(2);
        temp.setVisible(true);
        Product savedTemp = productRepository.save(temp);

        int threadCount = 5;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failedCount = new AtomicInteger(0);

        try {
            for (int i = 0; i < threadCount; i++) {
                pool.submit(() -> {
                    readyLatch.countDown();
                    try {
                        startLatch.await();
                        Integer updated = transactionTemplate.execute(
                                status -> productRepository.decreaseStockIfAvailable(savedTemp.getId(), 1));
                        if (updated != null && updated == 1) {
                            successCount.incrementAndGet();
                        } else {
                            failedCount.incrementAndGet();
                        }
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                    }
                });
            }

            readyLatch.await(10, TimeUnit.SECONDS);
            startLatch.countDown();
            pool.shutdown();
            pool.awaitTermination(30, TimeUnit.SECONDS);

            Product after = productRepository.findById(savedTemp.getId()).orElseThrow();
            assertThat(successCount.get()).isEqualTo(2);
            assertThat(failedCount.get()).isEqualTo(3);
            assertThat(after.getStockQuantity()).isZero();
        } finally {
            productRepository.deleteById(savedTemp.getId());
        }
    }
}

