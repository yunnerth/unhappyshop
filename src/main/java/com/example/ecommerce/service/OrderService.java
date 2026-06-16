package com.example.ecommerce.service;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import java.util.List;

public interface OrderService {
    /** 创建订单：扣库存、生成订单号、清空购物车 */
    Order createOrder(User user);

    /** 支付订单 */
    void payOrder(Order order);

    /** 取消订单（恢复库存） */
    void cancelOrder(Order order);

    /** 查询用户订单，按时间倒序 */
    List<Order> getUserOrders(User user);
}
