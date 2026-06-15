package com.obms.controller;

import com.obms.model.*;
import com.obms.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final BookService bookService;
    private final OrderService orderService;
    private final UserService userService;
    private final CartService cartService;

    public AdminController(BookService bookService, OrderService orderService,
                           UserService userService, CartService cartService) {
        this.bookService = bookService;
        this.orderService = orderService;
        this.userService = userService;
        this.cartService = cartService;
    }

    @GetMapping({"", "/dashboard"})
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails ud) {
        model.addAttribute("totalBooks", bookService.findAllBooks().size());
        model.addAttribute("totalOrders", orderService.findAllOrders().size());
        model.addAttribute("totalUsers", userService.findAllUsers().size());
        model.addAttribute("recentOrders", orderService.findAllOrders().stream().limit(5).toList());
        addCartCount(model, ud);
        return "admin/dashboard";
    }

    @GetMapping("/books")
    public String manageBooks(Model model, @AuthenticationPrincipal UserDetails ud) {
        model.addAttribute("books", bookService.findAllBooks());
        model.addAttribute("categories", bookService.findAllCategories());
        model.addAttribute("newBook", new Book());
        addCartCount(model, ud);
        return "admin/books";
    }

    @PostMapping("/books/save")
    public String saveBook(@ModelAttribute Book book,
                           @RequestParam Long categoryId,
                           RedirectAttributes redirectAttrs) {
        try {
            book.setCategory(bookService.findCategoryById(categoryId));
            bookService.saveBook(book);
            redirectAttrs.addFlashAttribute("success", "Book saved successfully!");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/books";
    }

    @GetMapping("/books/edit/{id}")
    public String editBook(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails ud) {
        model.addAttribute("book", bookService.findById(id));
        model.addAttribute("categories", bookService.findAllCategories());
        addCartCount(model, ud);
        return "admin/edit-book";
    }

    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            bookService.deleteBook(id);
            redirectAttrs.addFlashAttribute("success", "Book deleted.");
        } catch (RuntimeException e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete: " + e.getMessage());
        }
        return "redirect:/admin/books";
    }

    @PostMapping("/categories/save")
    public String saveCategory(@ModelAttribute Category category, RedirectAttributes redirectAttrs) {
        bookService.saveCategory(category);
        redirectAttrs.addFlashAttribute("success", "Category saved!");
        return "redirect:/admin/books";
    }

    @PostMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        bookService.deleteCategory(id);
        redirectAttrs.addFlashAttribute("success", "Category deleted.");
        return "redirect:/admin/books";
    }

    @GetMapping("/orders")
    public String manageOrders(Model model, @AuthenticationPrincipal UserDetails ud) {
        model.addAttribute("orders", orderService.findAllOrders());
        model.addAttribute("statuses", Order.OrderStatus.values());
        addCartCount(model, ud);
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                    @RequestParam Order.OrderStatus status,
                                    RedirectAttributes redirectAttrs) {
        orderService.updateOrderStatus(id, status);
        redirectAttrs.addFlashAttribute("success", "Order status updated.");
        return "redirect:/admin/orders";
    }

    private void addCartCount(Model model, UserDetails ud) {
        if (ud != null) {
            model.addAttribute("cartCount", cartService.getCartItemCount(
                    userService.findByUsername(ud.getUsername())));
        }
    }
}
