package com.example.ecommerce.service;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import java.util.List;

public interface OrderService {
    Order createOrder(User user);

    List<Order> getUserOrders(User user);
}
