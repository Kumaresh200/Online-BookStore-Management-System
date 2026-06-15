package com.obms.controller;

import com.obms.model.*;
import com.obms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payment")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;

    public PaymentController(PaymentService paymentService, OrderService orderService,
                             UserService userService, CartService cartService) {
        this.paymentService = paymentService;
        this.orderService = orderService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @PostMapping("/process/{orderId}")
    public String processPayment(@PathVariable Long orderId,
                                 @RequestParam String paymentMethod,
                                 @AuthenticationPrincipal UserDetails userDetails,
                                 RedirectAttributes redirectAttrs) {
        try {
            paymentService.processPayment(orderId, paymentMethod);
            return "redirect:/payment/success/" + orderId;
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders/payment/" + orderId;
        }
    }

    @GetMapping("/success/{orderId}")
    public String paymentSuccess(@PathVariable Long orderId, Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("order", orderService.findById(orderId));
        model.addAttribute("payment", paymentService.findByOrderId(orderId));
        model.addAttribute("cartCount", cartService.getCartItemCount(user));
        return "payment/success";
    }
}
