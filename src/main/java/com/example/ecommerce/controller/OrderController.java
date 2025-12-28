package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/list")
    public String orderList(@AuthenticationPrincipal CustomUserDetails authUser, Model model) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("orders", orderService.getUserOrders(user));
        return "order_list";
    }

    @GetMapping("/detail/{id}")
    public String orderDetail(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails authUser, Model model) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        Order order = orderService.getUserOrders(user).stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (order == null) {
            return "redirect:/order/list?error=notfound";
        }
        model.addAttribute("order", order);
        return "order_detail";
    }

    @RequestMapping("/success")
    public String success() {
        return "order_success";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal CustomUserDetails authUser) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        try {
            orderService.createOrder(user);
            return "redirect:/order/success";
        } catch (Exception e) {
            return "redirect:/cart?error=" + e.getMessage();
        }
    }
}
