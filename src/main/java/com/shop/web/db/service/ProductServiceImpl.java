package com.shop.web.db.service;

import com.shop.web.db.entity.Product;
import com.shop.web.db.exception.ProductException;
import com.shop.web.db.repository.ProductRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    ExcelToObjectService excelToObjectService;

    @Autowired
    ProductRepository productRepository;

    public PageImpl<Product> getProduct(int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Product> products = productRepository.findAll(pageable);
            return new PageImpl<>(products.getContent(), products.getPageable(), products.getTotalElements());
        } catch (Exception e) {
            throw new ProductException(e.getMessage());
        }
    }

    @Override
    public List<Product> getAllProductById(List<String> ids) {
        return (List<Product>) productRepository.findAllById(ids);
    }

    public void deleteProduct(String productId) {
        try {
            productRepository.deleteById(productId);
        } catch (Exception e) {
            throw new ProductException(e.getMessage());
        }
    }

    public Product updateProduct(Product product) {
        try {
            Product existingProduct = productRepository.findById(product.getId()).get();
            BeanUtils.copyProperties(product, existingProduct);
            return productRepository.save(existingProduct);
        } catch (Exception e) {
            throw new ProductException(e.getMessage());
        }
    }

    @Override
    public List<Product> parseExcelFile(InputStream inputStream) {
        List<Product> products = excelToObjectService.parseExcelFile(inputStream);
        productRepository.saveAll(products);
        return products;
    }

    @Override
    public Product getProduct(String productId) {
        return productRepository.findById(productId).get();
    }

    @Override
    public PageImpl<Product> getProductsByBrand(String brand, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return productRepository.findByBrand(brand,pageable);
    }

    public List<Product> saveProduct(final List<Product> products) {
        return productRepository.saveAll(products);
    }

    @Override
    public PageImpl<Product> getProductByText(String query, int page, int size) {
        try {
            Pageable pageable = PageRequest.of(page, size);
            String regex = ".*" + query + ".*";
            return productRepository.findByNameContaining(regex, pageable);
        } catch (Exception e) {
            throw new ProductException(e.getMessage());
        }
    }
}
