package com.example.ecommerce.controller;

import com.example.ecommerce.service.ProductService;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/admin/products")
public class AdminController {

    private final ProductService productService;

    public AdminController(ProductService productService) {
        this.productService = productService;
    }

    /** 管理端商品列表 */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/products";
    }

    /** 新增商品表单 */
    @GetMapping("/add")
    public String addForm() {
        return "admin/product_form";
    }

    /** 新增商品提交 */
    @PostMapping("/add")
    public String add(@RequestParam String name,
                      @RequestParam String description,
                      @RequestParam BigDecimal price,
                      @RequestParam Integer stock,
                      @RequestParam(required = false) String imageUrl,
                      RedirectAttributes ra) {
        productService.addProduct(name, description, price, stock, imageUrl);
        ra.addFlashAttribute("message", "商品添加成功");
        return "redirect:/admin/products";
    }

    /** 编辑商品表单 */
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        return "admin/product_form";
    }

    /** 编辑商品提交 */
    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @RequestParam String name,
                       @RequestParam String description,
                       @RequestParam BigDecimal price,
                       @RequestParam Integer stock,
                       @RequestParam(required = false) String imageUrl,
                       RedirectAttributes ra) {
        try {
            productService.updateProduct(id, name, description, price, stock, imageUrl);
            ra.addFlashAttribute("message", "商品修改成功");
        } catch (ObjectOptimisticLockingFailureException e) {
            ra.addFlashAttribute("error", "商品已被其他操作修改，请刷新后重新编辑");
        }
        return "redirect:/admin/products";
    }

    /** 删除商品 */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productService.deleteProduct(id);
            ra.addFlashAttribute("message", "商品已删除");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "删除失败: " + e.getMessage());
        }
        return "redirect:/admin/products";
    }
}
