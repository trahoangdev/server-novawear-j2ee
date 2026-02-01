package com.novawear.ecommerce_admin_api.config;

import com.novawear.ecommerce_admin_api.entity.*;
import com.novawear.ecommerce_admin_api.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            log.info("Data already seeded, skipping");
            return;
        }

        log.info("Seeding initial data...");

        Role adminRole = new Role();
        adminRole.setName(Role.RoleName.ADMIN);
        adminRole = roleRepository.save(adminRole);

        Role userRole = new Role();
        userRole.setName(Role.RoleName.USER);
        userRole = roleRepository.save(userRole);

        User admin = new User();
        admin.setEmail("admin@novawear.com");
        admin.setPassword(passwordEncoder.encode("Admin@123"));
        admin.setFullName("Administrator");
        admin.getRoles().add(adminRole);
        userRepository.save(admin);

        User testUser = new User();
        testUser.setEmail("user@novawear.com");
        testUser.setPassword(passwordEncoder.encode("User@123"));
        testUser.setFullName("Test User");
        testUser.getRoles().add(userRole);
        userRepository.save(testUser);

        Category men = new Category();
        men.setName("Men");
        men.setSlug("men");
        men.setDescription("Men Fashion");
        men = categoryRepository.save(men);

        Category women = new Category();
        women.setName("Women");
        women.setSlug("women");
        women = categoryRepository.save(women);

        Category accessories = new Category();
        accessories.setName("Accessories");
        accessories.setSlug("brands");
        accessories = categoryRepository.save(accessories);

        createProduct("Loose Fit Hoodie", new BigDecimal("24.99"), men, 50,
                "Loose-fit sweatshirt hoodie in medium weight cotton-blend fabric.",
                List.of("/assets/product-hoodie-1.jpg"), List.of("S", "M", "L", "XL", "XXL"), 50);

        createProduct("Leather Bag", new BigDecimal("150.00"), accessories, 20,
                "Premium leather duffle bag with reinforced stitching.",
                List.of("/assets/product-bag.jpg"), List.of("S"), null);

        createProduct("Designer Sunglasses", new BigDecimal("399.00"), accessories, 15,
                "Luxury designer sunglasses with UV protection.",
                List.of("/assets/product-sunglasses.jpg"), List.of("S"), null);

        createProduct("Polo with Contrast Trims", new BigDecimal("212.00"), men, 30,
                "Classic polo shirt with contrast trim details.",
                List.of("/assets/product-polo.jpg"), List.of("S", "M", "L", "XL"), 20);

        createProduct("Striped Jacket", new BigDecimal("120.00"), men, 25,
                "Modern striped blazer jacket for a sharp look.",
                List.of("/assets/product-jacket.jpg"), List.of("S", "M", "L"), 25);

        createProduct("Gradient Graphic T-shirt", new BigDecimal("145.00"), men, 40,
                "Casual graphic t-shirt with unique gradient print design.",
                List.of("/assets/product-tshirt.jpg"), List.of("S", "M", "L", "XL", "XXL"), null);

        log.info("Seeding completed. Admin: admin@novawear.com / Admin@123");
    }

    private void createProduct(String name, BigDecimal price, Category category, int stock,
                               String description, List<String> images, List<String> sizes, Integer discount) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(price);
        p.setCategory(category);
        p.setStock(stock);
        p.setDescription(description);
        p.setImageUrls(images);
        p.setSizes(sizes);
        p.setDiscountPercent(discount);
        productRepository.save(p);
    }
}
