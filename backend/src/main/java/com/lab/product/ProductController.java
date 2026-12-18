package com.lab.product;

import com.lab.common.BizException;
import com.lab.common.Result;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 读多写少的典型接口 —— Day 2 会在这里加 Redis 缓存 */
@RestController
public class ProductController {
    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping("/api/products")
    public Result<List<Product>> list() {
        return Result.ok(productRepository.findAll());
    }

    @GetMapping("/api/products/{id}")
    public Result<Product> get(@PathVariable Long id) {
        return Result.ok(productRepository.findById(id)
                .orElseThrow(() -> new BizException(404, "商品不存在")));
    }
}
