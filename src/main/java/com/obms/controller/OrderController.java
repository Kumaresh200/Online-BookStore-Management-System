package com.obms.controller;

import com.obms.model.*;
import com.obms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;

    public OrderController(OrderService orderService, UserService userService, CartService cartService) {
        this.orderService = orderService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @GetMapping("/checkout")
    public String checkoutPage(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Cart cart = cartService.getCartByUser(user);
        if (cart.getItems().isEmpty()) return "redirect:/cart";
        model.addAttribute("cart", cart);
        model.addAttribute("total", cartService.calculateTotal(cart));
        model.addAttribute("user", user);
        model.addAttribute("cartCount", cart.getItems().stream().mapToInt(CartItem::getQuantity).sum());
        return "orders/checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@RequestParam String shippingAddress,
                             @AuthenticationPrincipal UserDetails userDetails,
                             RedirectAttributes redirectAttrs) {
        try {
            User user = userService.findByUsername(userDetails.getUsername());
            Order order = orderService.placeOrder(user, shippingAddress);
            return "redirect:/orders/payment/" + order.getId();
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/checkout";
        }
    }

    @GetMapping("/history")
    public String orderHistory(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("orders", orderService.getOrdersByUser(user));
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "orders/history";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Order order = orderService.findById(id);
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!order.getUser().getId().equals(user.getId()) && !isAdmin)
            return "redirect:/orders/history";
        model.addAttribute("order", order);
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "orders/detail";
    }

    @GetMapping("/payment/{orderId}")
    public String paymentPage(@PathVariable Long orderId, Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("order", orderService.findById(orderId));
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "payment/process";
    }
}
