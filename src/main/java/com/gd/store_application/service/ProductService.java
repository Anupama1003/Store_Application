package com.gd.store_application.service;

import com.gd.store_application.dto.ProductDTO;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public interface ProductService {
    List<ProductDTO> getAllProducts();
}
