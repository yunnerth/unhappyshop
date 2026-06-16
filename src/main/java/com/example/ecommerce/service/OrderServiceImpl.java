package com.example.ecommerce.service;

import com.example.ecommerce.entity.CartItem;
import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.OrderItem;
import com.example.ecommerce.entity.Product;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public OrderServiceImpl(OrderRepository orderRepository, CartRepository cartRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public Order createOrder(User user) {
        List<CartItem> cartItems = cartRepository.findByUser(user);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("购物车为空，无法结算");
        }

        // 1. 扣减库存（乐观锁保护并发）
        for (CartItem item : cartItems) {
            Product product = item.getProduct();
            product.decreaseStock(item.getQuantity());
            productRepository.save(product); // Hibernate 会在 commit 时检查 @Version
        }

        // 2. 计算总价
        BigDecimal total = cartItems.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. 生成订单号和过期时间
        String orderNumber = generateOrderNumber();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expireTime = now.plusMinutes(30); // 30分钟支付倒计时

        // 4. 创建订单
        Order order = new Order(user, total, "PENDING_PAYMENT", now, expireTime, orderNumber);
        orderRepository.save(order);

        // 5. 创建订单明细（商品快照）
        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = new OrderItem(
                    order,
                    cartItem.getProduct().getName(),
                    cartItem.getProduct().getPrice(),
                    cartItem.getQuantity()
            );
            order.getOrderItems().add(orderItem);
        }

        // 6. 清空购物车
        cartRepository.deleteAll(cartItems);
        return order;
    }

    @Override
    @Transactional
    public void payOrder(Order order) {
        if (!"PENDING_PAYMENT".equals(order.getStatus())) {
            throw new IllegalStateException("订单状态异常，无法支付");
        }
        if (order.isExpired()) {
            order.setStatus("CANCELLED");
            restoreStock(order);
            orderRepository.save(order);
            throw new IllegalStateException("订单已过期，请重新下单");
        }
        order.setStatus("PAID");
        orderRepository.save(order);
    }

    @Override
    @Transactional
    public void cancelOrder(Order order) {
        if (!"PENDING_PAYMENT".equals(order.getStatus())) {
            throw new IllegalStateException("只有待支付订单可以取消");
        }
        order.setStatus("CANCELLED");
        restoreStock(order);
        orderRepository.save(order);
    }

    @Override
    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    // ==================== 私有方法 ====================

    /** 恢复库存（取消订单或过期时调用） */
    private void restoreStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            productRepository.findByName(item.getProductName()).ifPresent(product -> {
                product.increaseStock(item.getQuantity());
                productRepository.save(product);
            });
        }
    }

    /** 生成订单号: 时间戳(14位) + 随机数(4位) = 18位 */
    private String generateOrderNumber() {
        String timestamp = java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                .format(LocalDateTime.now());
        String random = String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        return timestamp + random;
    }
}
