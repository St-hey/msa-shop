package com.example.shop.store;

import com.example.shop.common.NotFoundException;
import com.example.shop.product.ProductRepository;
import com.example.shop.product.ProductResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;

    @Transactional
    public StoreResponse open(Long sellerId, StoreRequest req) {
        return StoreResponse.from(storeRepository.save(Store.of(req.name(), sellerId)));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> products(Long storeId) {
        if (!storeRepository.existsById(storeId)) {
            throw new NotFoundException("상점이 없습니다");
        }
        return productRepository.findByStoreId(storeId).stream().map(ProductResponse::from).toList();
    }
}
