package com.shop.web.db.controller;

import com.shop.web.db.entity.Product;
import com.shop.web.db.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
public class ProductController {

    @Autowired
    ProductService productService;

    @PostMapping("/product/add")
    public List<Product> addProduct(@RequestBody List<Product> products) {
        return productService.saveProduct(products);
    }

    @GetMapping("/product/get")
    public Product getProduct(@RequestParam String productId) {
        return productService.getProduct(productId);
    }

    @PutMapping("/product/update")
    public Product addProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    @GetMapping("/product/getAll")
    public PageImpl<Product> getAllProducts(@RequestParam int page, @RequestParam int size) {
        return productService.getProduct(page, size);
    }

    @PostMapping("/product/getAllById")
    public List<Product> getAllProducts(@RequestBody List<String> ids) {
        return productService.getAllProductById(ids);
    }

    @DeleteMapping("/product/{productId}")
    public ResponseEntity<String> removeProduct(@PathVariable String productId) {
        productService.deleteProduct(productId);
        return new ResponseEntity<>(
                "Product Removed!!", HttpStatus.OK);
    }

    @GetMapping("/product")
    public ResponseEntity<PageImpl<Product>> getProductWithQuery(@RequestParam(required = false) String query,
                                                                 @RequestParam(required = false) String brand,
                                                                 @RequestParam int page,
                                                                 @RequestParam int size) {
        PageImpl<Product> product;
        if (query != null) {
            product = productService.getProductByText(query, page, size);
        } else {
            product = productService.getProductsByBrand(brand, page, size);
        }
        return new ResponseEntity<>(product, HttpStatus.OK);
    }

    @PostMapping("/upload")
    public ResponseEntity<List<Product>> uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            List<Product> products = productService.parseExcelFile(file.getInputStream());
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
