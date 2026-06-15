package com.obms.service;

import com.obms.model.Book;
import com.obms.model.Category;
import com.obms.repository.BookRepository;
import com.obms.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    public BookService(BookRepository bookRepository, CategoryRepository categoryRepository) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<Book> findAllBooks() { return bookRepository.findAll(); }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found: " + id));
    }

    public List<Book> searchBooks(String keyword, Long categoryId) {
        if (keyword == null || keyword.isBlank()) {
            if (categoryId != null) {
                Category cat = categoryRepository.findById(categoryId).orElse(null);
                return cat != null ? bookRepository.findByCategory(cat) : bookRepository.findAll();
            }
            return bookRepository.findAll();
        }
        if (categoryId != null) return bookRepository.searchBooksWithCategory(keyword, categoryId);
        return bookRepository.searchBooks(keyword);
    }

    public List<Book> findLatestBooks() { return bookRepository.findTop8ByOrderByIdDesc(); }
    public List<Category> findAllCategories() { return categoryRepository.findAll(); }

    public Category findCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
    }

    @Transactional
    public Book saveBook(Book book) { return bookRepository.save(book); }

    @Transactional
    public void deleteBook(Long id) { bookRepository.deleteById(id); }

    @Transactional
    public Category saveCategory(Category category) { return categoryRepository.save(category); }

    @Transactional
    public void deleteCategory(Long id) { categoryRepository.deleteById(id); }
}
