package com.obms.controller;

import com.obms.model.*;
import com.obms.service.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private final UserService userService;
    private final CartService cartService;

    public BookController(BookService bookService, UserService userService, CartService cartService) {
        this.bookService = bookService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @GetMapping
    public String listBooks(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) Long categoryId,
                            Model model,
                            @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("books", bookService.searchBooks(keyword, categoryId));
        model.addAttribute("categories", bookService.findAllCategories());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", categoryId);
        addCartCount(model, userDetails);
        return "books/list";
    }

    @GetMapping("/{id}")
    public String bookDetail(@PathVariable Long id, Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("book", bookService.findById(id));
        addCartCount(model, userDetails);
        return "books/detail";
    }

    private void addCartCount(Model model, UserDetails userDetails) {
        if (userDetails != null) {
            User user = userService.findByUsername(userDetails.getUsername());
            model.addAttribute("cartCount", cartService.getCartItemCount(user));
        }
    }
}
