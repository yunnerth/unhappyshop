package com.example.ecommerce.scheduler;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 定时扫描过期未支付的订单，自动取消并恢复库存。
 */
@Component
public class OrderCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(OrderCleanupScheduler.class);

    private final OrderRepository orderRepository;
    private final OrderService orderService;

    public OrderCleanupScheduler(OrderRepository orderRepository, OrderService orderService) {
        this.orderRepository = orderRepository;
        this.orderService = orderService;
    }

    /** 每 10 秒扫描一次过期订单（兜底：处理用户关浏览器、断网等前端无法通知的场景） */
    @Scheduled(fixedDelay = 10_000)
    public void cancelExpiredOrders() {
        List<Order> expiredOrders = orderRepository.findByStatusAndExpireTimeBefore(
                "PENDING_PAYMENT", LocalDateTime.now());

        for (Order order : expiredOrders) {
            try {
                orderService.cancelOrder(order);
                log.info("订单 {} 已超时自动取消", order.getOrderNumber());
            } catch (Exception e) {
                log.error("取消订单 {} 失败: {}", order.getOrderNumber(), e.getMessage());
            }
        }
    }
}
