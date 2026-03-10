package com.gd.store_application.service;

import com.gd.store_application.dto.ProductDTO;
import com.gd.store_application.model.Product;
import com.gd.store_application.repository.ProductRepository;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::covertToDTO)
                .collect(Collectors.toList());
    }

    private ProductDTO covertToDTO(Product product) {
        return new ProductDTO(
                product.getId(), product.getTitle(), product.getAvailable(), product.getPrice());
    }
}
