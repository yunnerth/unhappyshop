package com.example.ecommerce.controller;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/order/pay")
public class PaymentController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public PaymentController(OrderService orderService, OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    /** 支付页面：显示订单信息 + 倒计时 */
    @GetMapping("/{id}")
    public String payPage(@PathVariable Long id,
                          @AuthenticationPrincipal CustomUserDetails authUser,
                          Model model) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        Order order = orderRepository.findByIdAndUser(id, user).orElse(null);
        if (order == null) {
            return "redirect:/order/list";
        }
        if ("CANCELLED".equals(order.getStatus())) {
            model.addAttribute("order", order);
            model.addAttribute("error", "该订单已被取消");
            return "payment";
        }
        if ("PAID".equals(order.getStatus())) {
            return "redirect:/order/detail/" + id;
        }
        // 第二层防护：加载支付页时当场检查是否过期，过期则即时取消
        if ("PENDING_PAYMENT".equals(order.getStatus()) && order.isExpired()) {
            orderService.cancelOrder(order);
            // 重新加载以获取最新状态
            order = orderRepository.findByIdAndUser(id, user).orElse(order);
            model.addAttribute("order", order);
            model.addAttribute("error", "订单已过期，已被系统自动取消，库存已恢复");
            return "payment";
        }
        model.addAttribute("order", order);
        return "payment";
    }

    /** 确认支付 */
    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id,
                          @AuthenticationPrincipal CustomUserDetails authUser,
                          RedirectAttributes ra) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        Order order = orderRepository.findByIdAndUser(id, user).orElse(null);
        if (order == null) {
            return "redirect:/order/list";
        }
        try {
            orderService.payOrder(order);
            ra.addFlashAttribute("message", "支付成功！");
            return "redirect:/order/detail/" + id;
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/order/pay/" + id;
        }
    }

    /** 取消订单 */
    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal CustomUserDetails authUser,
                         RedirectAttributes ra) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        Order order = orderRepository.findByIdAndUser(id, user).orElse(null);
        if (order == null) {
            return "redirect:/order/list";
        }
        try {
            orderService.cancelOrder(order);
            ra.addFlashAttribute("message", "订单已取消，库存已恢复");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/order/list";
    }
}
