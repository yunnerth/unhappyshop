package com.example.ecommerce.controller;

import com.example.ecommerce.entity.User;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.service.CartService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public String viewCart(Model model, @AuthenticationPrincipal CustomUserDetails authUser,
                           @RequestParam(required = false) String error) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("cartItems", cartService.getUserCart(user));
        model.addAttribute("total", cartService.calculateTotal(user));
        model.addAttribute("errorMessage", error);
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") Integer quantity,
                            @AuthenticationPrincipal CustomUserDetails authUser,
                            RedirectAttributes redirectAttributes) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        cartService.addToCart(user, productId, quantity);
        redirectAttributes.addFlashAttribute("message", "已添加到购物车");
        return "redirect:/cart";
    }

    @PostMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id,
                                 @AuthenticationPrincipal CustomUserDetails authUser,
                                 RedirectAttributes redirectAttributes) {
        User user = authUser != null ? authUser.getUser() : null;
        if (user == null) {
            return "redirect:/login";
        }
        cartService.removeFromCart(user, id);
        redirectAttributes.addFlashAttribute("message", "已从购物车移除");
        return "redirect:/cart";
    }
}
