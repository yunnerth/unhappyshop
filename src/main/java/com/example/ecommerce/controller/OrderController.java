package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.service.OrderService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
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
        Order order = orderRepository.findByIdAndUser(id, user).orElse(null);
        if (order == null) {
            return "redirect:/order/list";
        }
        model.addAttribute("order", order);
        return "order_detail";
    }

    @GetMapping("/success")
    public String success(@AuthenticationPrincipal CustomUserDetails authUser, Model model) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        return "order_success";
    }

    @PostMapping("/checkout")
    public String checkout(@AuthenticationPrincipal CustomUserDetails authUser, RedirectAttributes redirectAttributes) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        // 乐观锁冲突时自动重试（最多3次），每次重试都会重新读取商品最新版本
        for (int attempt = 0; attempt < 3; attempt++) {
            try {
                Order order = orderService.createOrder(user);
                return "redirect:/order/pay/" + order.getId();
            } catch (ObjectOptimisticLockingFailureException e) {
                if (attempt == 2) {
                    redirectAttributes.addFlashAttribute("error",
                            "下单失败：商品信息刚刚被更新，请刷新页面后重新下单");
                    return "redirect:/cart";
                }
                // 重试：下一轮 createOrder 会重新读取商品最新版本
            } catch (IllegalStateException e) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/cart";
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("error", "下单失败：" + e.getMessage());
                return "redirect:/cart";
            }
        }
        // 理论上不会到达这里（所有路径都在上面 return），仅作兜底
        return "redirect:/cart";
    }
}
