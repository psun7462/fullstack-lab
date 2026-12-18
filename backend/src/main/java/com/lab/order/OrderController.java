package com.lab.order;

import com.lab.auth.AuthInterceptor;
import com.lab.common.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public record CreateOrderReq(@NotNull Long productId, @NotNull @Min(1) @Max(10) Integer quantity) {}

    @PostMapping("/api/orders")
    public Result<Order> create(@RequestAttribute(AuthInterceptor.USER_ID) Long userId,
                                @Valid @RequestBody CreateOrderReq req) {
        return Result.ok(orderService.create(userId, req.productId(), req.quantity()));
    }

    @GetMapping("/api/orders")
    public Result<List<Order>> mine(@RequestAttribute(AuthInterceptor.USER_ID) Long userId) {
        return Result.ok(orderService.listMine(userId));
    }
}
