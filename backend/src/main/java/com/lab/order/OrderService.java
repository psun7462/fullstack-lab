package com.lab.order;

import com.lab.common.BizException;
import com.lab.product.Product;
import com.lab.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    /**
     * 下单 = 扣库存 + 写订单，两步必须同时成功或同时失败 → @Transactional（数据库事务）。
     *
     * ⚠ 故意留的坑（Day 3 压测时会暴露）：
     *   "先查库存 → 判断 → 再写回" 不是原子操作。
     *   两个请求同时读到 stock=1，都判断通过，都写回 0 → 卖出 2 件，超卖！
     *   解决方案留到 Day 3：SQL 条件更新 / 乐观锁 / Redis 预扣 + MQ。
     */
    @Transactional
    public Order create(Long userId, Long productId, int quantity) {
        Product p = productRepository.findById(productId)
                .orElseThrow(() -> new BizException(404, "商品不存在"));
        if (p.stock < quantity) {
            throw new BizException(2001, "库存不足");
        }
        p.stock = p.stock - quantity;
        productRepository.save(p);

        Order o = new Order();
        o.userId = userId;
        o.productId = p.id;
        o.productName = p.name;
        o.quantity = quantity;
        o.amount = p.price.multiply(BigDecimal.valueOf(quantity));
        return orderRepository.save(o);
    }

    public List<Order> listMine(Long userId) {
        return orderRepository.findByUserIdOrderByIdDesc(userId);
    }
}
