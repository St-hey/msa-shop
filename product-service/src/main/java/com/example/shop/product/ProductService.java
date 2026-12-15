package com.example.shop.product;

import com.example.shop.common.ForbiddenException;
import com.example.shop.common.NotFoundException;
import com.example.shop.store.Store;
import com.example.shop.store.StoreRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StoreRepository storeRepository;
    private final ProductProperties productProperties;

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
    }

    @Transactional
    public ProductResponse register(Long sellerId, ProductRequest req) {
        Store store = storeRepository.findById(req.storeId())
                .orElseThrow(() -> new NotFoundException("상점이 없습니다"));
        if (!store.isOwnedBy(sellerId)) {
            throw new ForbiddenException("자기 상점에만 상품을 등록할 수 있습니다");
        }
        Product product = Product.of(req.name(), req.price(), req.stock(), req.origin(), store);
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse decreaseStock(Long id, int quantity) {
        delay();
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
        product.decreaseStock(quantity);
        log.info("재고 차감 productId={} quantity={} 남은 재고={}", id, quantity, product.getStock());
        return ProductResponse.from(product);
    }

    @Transactional
    public boolean tryDecreaseStock(Long id, int quantity) {
        delay();
        Product product = productRepository.findById(id).orElse(null);
        if (product == null || product.getStock() < quantity) {
            log.info("재고 부족 productId={} quantity={}", id, quantity);
            return false;
        }
        product.decreaseStock(quantity);
        log.info("재고 차감 productId={} quantity={} 남은 재고={}", id, quantity, product.getStock());
        return true;
    }

    private void delay() {
        long delayMs = productProperties.getStockDelayMs();
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
