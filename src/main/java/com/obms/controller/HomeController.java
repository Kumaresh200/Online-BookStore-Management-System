package com.obms.controller;

import com.obms.model.*;
import com.obms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final BookService bookService;
    private final UserService userService;
    private final CartService cartService;

    public HomeController(BookService bookService, UserService userService, CartService cartService) {
        this.bookService = bookService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("latestBooks", bookService.findLatestBooks());
        model.addAttribute("categories", bookService.findAllCategories());
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            model.addAttribute("cartCount", cartService.getCartItemCount(user));
        }
        return "home";
    }

    @GetMapping("/error/403")
    public String accessDenied() { return "error/403"; }
}
