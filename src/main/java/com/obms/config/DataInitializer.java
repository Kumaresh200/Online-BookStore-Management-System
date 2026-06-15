package com.obms.config;

import com.obms.model.*;
import com.obms.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, CategoryRepository categoryRepository,
                           BookRepository bookRepository, CartRepository cartRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.cartRepository = cartRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Data already initialized. Skipping...");
            return;
        }
        log.info("Initializing sample data...");

        // Admin
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@obms.com");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("System Administrator");
        admin.setRole(User.Role.ADMIN);
        admin = userRepository.save(admin);
        Cart adminCart = new Cart();
        adminCart.setUser(admin);
        cartRepository.save(adminCart);

        // Customer
        User customer = new User();
        customer.setUsername("john");
        customer.setEmail("john@example.com");
        customer.setPassword(passwordEncoder.encode("john123"));
        customer.setFullName("John Doe");
        customer.setAddress("123 Main St, Springfield");
        customer.setPhone("555-1234");
        customer.setRole(User.Role.CUSTOMER);
        customer = userRepository.save(customer);
        Cart customerCart = new Cart();
        customerCart.setUser(customer);
        cartRepository.save(customerCart);

        // Categories
        Category fiction = saveCategory("Fiction", "Fictional novels and stories");
        Category science = saveCategory("Science", "Science and technology books");
        Category history = saveCategory("History", "Historical events and biographies");
        Category selfHelp = saveCategory("Self-Help", "Personal development and motivation");
        Category programming = saveCategory("Programming", "Software development and computer science");

        // Books
        saveBook("The Great Gatsby", "F. Scott Fitzgerald", "978-0-7432-7356-5",
                "A story of the mysteriously wealthy Jay Gatsby.", "12.99", 50, fiction,
                "https://covers.openlibrary.org/b/isbn/9780743273565-L.jpg");
        saveBook("To Kill a Mockingbird", "Harper Lee", "978-0-06-112008-4",
                "A novel of a childhood in a sleepy Southern town.", "14.99", 40, fiction,
                "https://covers.openlibrary.org/b/isbn/9780061120084-L.jpg");
        saveBook("A Brief History of Time", "Stephen Hawking", "978-0-553-38016-3",
                "A landmark volume in science writing.", "16.99", 30, science,
                "https://covers.openlibrary.org/b/isbn/9780553380163-L.jpg");
        saveBook("Sapiens: A Brief History of Humankind", "Yuval Noah Harari", "978-0-06-231609-7",
                "A brief history of humankind.", "18.99", 35, history,
                "https://covers.openlibrary.org/b/isbn/9780062316097-L.jpg");
        saveBook("Atomic Habits", "James Clear", "978-0-7352-1129-2",
                "Build good habits & break bad ones.", "19.99", 60, selfHelp,
                "https://covers.openlibrary.org/b/isbn/9780735211292-L.jpg");
        saveBook("Clean Code", "Robert C. Martin", "978-0-13-235088-4",
                "A handbook of agile software craftsmanship.", "39.99", 25, programming,
                "https://covers.openlibrary.org/b/isbn/9780132350884-L.jpg");
        saveBook("The Pragmatic Programmer", "David Thomas, Andrew Hunt", "978-0-13-595705-9",
                "From journeyman to master.", "44.99", 20, programming,
                "https://covers.openlibrary.org/b/isbn/9780135957059-L.jpg");
        saveBook("1984", "George Orwell", "978-0-45-228285-3",
                "A dystopian novel set in a totalitarian society.", "11.99", 55, fiction,
                "https://covers.openlibrary.org/b/isbn/9780452282858-L.jpg");

        log.info("Sample data initialized! Admin: admin/admin123 | Customer: john/john123");
    }

    private Category saveCategory(String name, String description) {
        Category cat = new Category();
        cat.setName(name);
        cat.setDescription(description);
        return categoryRepository.save(cat);
    }

    private void saveBook(String title, String author, String isbn, String description,
                          String price, int stock, Category category, String imageUrl) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setDescription(description);
        book.setPrice(new BigDecimal(price));
        book.setStockQuantity(stock);
        book.setCategory(category);
        book.setImageUrl(imageUrl);
        bookRepository.save(book);
    }
}
