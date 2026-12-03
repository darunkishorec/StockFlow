package com.stockflow.config;

import com.stockflow.model.*;
import com.stockflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final SaleRepository saleRepository;

    @Value("${stockflow.default-owner.username}")
    private String defaultUsername;

    @Value("${stockflow.default-owner.password}")
    private String defaultPassword;

    @Override
    @Transactional
    public void run(String... args) {
        ensureDefaultUser();

        if (productRepository.count() == 0) {
            seedData();
        }
    }

    private void ensureDefaultUser() {
        if (!userRepository.existsByUsername(defaultUsername)) {
            User owner = User.builder()
                    .username(defaultUsername)
                    .password(passwordEncoder.encode(defaultPassword))
                    .role(Role.OWNER)
                    .build();
            userRepository.save(owner);
        }
    }

    private void seedData() {
        // ── Suppliers ──────────────────────────────────────────────────────────
        Supplier freshFoods    = save(supplier("Fresh Foods Ltd",     "555-0100", "orders@freshfoods.com",     "123 Market St, New York, NY 10001"));
        Supplier dailyDairy    = save(supplier("Daily Dairy Co",      "555-0200", "contact@dailydairy.com",    "456 Farm Rd, Chicago, IL 60601"));
        Supplier bakersBest    = save(supplier("Baker's Best",        "555-0300", "sales@bakersbest.com",      "789 Wheat Ave, Boston, MA 02101"));
        Supplier beverageWorld = save(supplier("Beverage World",      "555-0400", "info@beverageworld.com",    "321 Drink Blvd, Los Angeles, CA 90001"));
        Supplier organicProd   = save(supplier("Organic Produce Inc", "555-0500", "orders@organicproduce.com", "654 Green Way, Portland, OR 97201"));

        // ── Products ───────────────────────────────────────────────────────────
        List<Product> products = new ArrayList<>();

        // Dairy
        products.add(save(product("Whole Milk 1L",        "MILK-001", "Dairy",     60.00,  45, 15, dailyDairy)));
        products.add(save(product("Organic Butter 250g",  "BUTR-001", "Dairy",    280.00,   8, 10, dailyDairy)));
        products.add(save(product("Greek Yogurt 500g",    "YOGT-001", "Dairy",    120.00,  22, 12, dailyDairy)));
        products.add(save(product("Fresh Paneer 200g",    "PNIR-001", "Dairy",     85.00,  15, 10, dailyDairy)));
        products.add(save(product("Cheddar Cheese 200g",  "CHES-001", "Dairy",    180.00,  12,  8, dailyDairy)));

        // Bakery
        products.add(save(product("Whole Wheat Bread",    "BRED-001", "Bakery",    45.00,  18, 20, bakersBest)));
        products.add(save(product("Croissants 6pk",       "CROI-001", "Bakery",   150.00,   3,  8, bakersBest)));
        products.add(save(product("Multigrain Buns 4pk",  "BUNS-001", "Bakery",    40.00,  25, 15, bakersBest)));
        products.add(save(product("Chocolate Muffins 4pk","MUFF-001", "Bakery",   120.00,  10, 12, bakersBest)));

        // Produce
        products.add(save(product("Organic Bananas 1kg",  "BANA-001", "Produce",   50.00,  65, 25, organicProd)));
        products.add(save(product("Fresh Strawberries 250g","STRW-001","Produce",  180.00,  12, 15, organicProd)));
        products.add(save(product("Baby Spinach 200g",    "SPIN-001", "Produce",    45.00,   0, 10, organicProd)));
        products.add(save(product("Red Tomatoes 1kg",     "TOMA-001", "Produce",    60.00,  40, 20, organicProd)));
        products.add(save(product("Fresh Carrots 500g",   "CARR-001", "Produce",    35.00,   5, 15, organicProd)));
        products.add(save(product("Green Capsicum 500g",  "CAPS-001", "Produce",    70.00,  18, 12, organicProd)));

        // Beverages
        products.add(save(product("Orange Juice 1L",      "OJUI-001", "Beverages", 120.00,  28, 18, beverageWorld)));
        products.add(save(product("Green Tea 20 Bags",    "GTEA-001", "Beverages", 150.00,  35, 12, beverageWorld)));
        products.add(save(product("Mineral Water 1L",     "WATR-001", "Beverages",  20.00,  80, 30, beverageWorld)));
        products.add(save(product("Cold Coffee 200ml",    "COFF-001", "Beverages",  45.00,  22, 20, beverageWorld)));

        // Snacks
        products.add(save(product("Potato Chips 100g",    "CHIP-001", "Snacks",     30.00,  40, 25, freshFoods)));
        products.add(save(product("Mixed Nuts 200g",      "NUTS-001", "Snacks",    250.00,  15, 10, freshFoods)));
        products.add(save(product("Chocolate Bar 50g",    "CHOC-001", "Snacks",     40.00,   2, 20, freshFoods)));
        products.add(save(product("Energy Bars 6pk",      "ENRG-001", "Snacks",    180.00,  18, 12, freshFoods)));

        seedSales(products);
    }

    /**
     * Creates historical sales records spread over the last 30 days.
     * Stock is NOT deducted here — the displayed stock quantities represent
     * the current on-hand level after all historical activity.
     */
    private void seedSales(List<Product> products) {
        Random random = new Random(42); // fixed seed for reproducibility
        LocalDateTime now = LocalDateTime.now();

        for (int i = 0; i < 15; i++) {
            LocalDateTime saleDate = now.minusDays(random.nextInt(30))
                                        .minusHours(random.nextInt(12));

            Sale sale = Sale.builder()
                    .saleDate(saleDate)
                    .totalAmount(BigDecimal.ZERO)
                    .build();

            int itemCount = 1 + random.nextInt(4);
            BigDecimal total = BigDecimal.ZERO;

            for (int j = 0; j < itemCount; j++) {
                Product product = products.get(random.nextInt(products.size()));
                int quantity = 1 + random.nextInt(4);
                BigDecimal lineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
                total = total.add(lineTotal);

                SaleItem item = SaleItem.builder()
                        .product(product)
                        .quantity(quantity)
                        .priceAtSale(product.getPrice())
                        .build();
                sale.addItem(item);  // uses cascade — no separate saleItemRepository.save()
            }

            sale.setTotalAmount(total);
            saleRepository.save(sale);
        }
    }

    // ── Builder helpers ────────────────────────────────────────────────────────

    private Supplier supplier(String name, String phone, String email, String address) {
        return Supplier.builder()
                .name(name).contactPhone(phone).email(email).address(address)
                .build();
    }

    private Product product(String name, String sku, String category,
                            double price, int stock, int threshold, Supplier supplier) {
        return Product.builder()
                .name(name).sku(sku).category(category)
                .price(BigDecimal.valueOf(price))
                .stockQuantity(stock)
                .lowStockThreshold(threshold)
                .supplier(supplier)
                .build();
    }

    private Supplier save(Supplier s) { return supplierRepository.save(s); }
    private Product  save(Product p)  { return productRepository.save(p); }
}
