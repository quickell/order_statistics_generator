package com.orders.statistics.statistics;

import com.orders.statistics.model.Order;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class StatisticsCalculatorTest {
    
    private StatisticsCalculator calculator;
    private List<Order> orders;
    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        calculator = new StatisticsCalculator();
        orders = new ArrayList<>();
        
        // TEST DATA
        orders.add(new Order("ORD001", "CLI001", LocalDate.of(2027, 1, 15),
                            "completed", "Electronics, Computers", 1500.50, "credit_card"));
        orders.add(new Order("ORD002", "CLI002", LocalDate.of(2023, 1, 16),
                            "pending", "Books, Education", 250.00, "paypal"));
        orders.add(new Order("ORD003", "CLI001", LocalDate.of(2026, 1, 17),
                            "completed", "Electronics", 800.00, "credit_card"));
        orders.add(new Order("ORD004", "CLI003", LocalDate.of(2020, 1, 18),
                            "cancelled", "Books", 100.00, "cash"));
    }
    
    //TEST STATUS
    @Test
    void testCalculateStatisticsByStatus() {
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "status");
        
        assertEquals(2, statistics.get("completed"));
        assertEquals(1, statistics.get("pending"));
        assertEquals(1, statistics.get("cancelled"));
    }
    
    //TEST CLIENT ID
    @Test
    void testCalculateStatisticsByClientId() {
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "client_id");
        
        assertEquals(2, statistics.get("CLI001"));
        assertEquals(1, statistics.get("CLI002"));
        assertEquals(1, statistics.get("CLI003"));
    }
    
    //TEST CATEGORIES
    @Test
    void testCalculateStatisticsByCategories() {
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "categories");
        
        assertEquals(2, statistics.get("Electronics"));
        assertEquals(1, statistics.get("Computers"));
        assertEquals(2, statistics.get("Books"));
        assertEquals(1, statistics.get("Education"));
    }
    
    //TEST PAYMENT METHOD
    @Test
    void testCalculateStatisticsByPaymentMethod() {
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "payment_method");
        
        assertEquals(2, statistics.get("credit_card"));
        assertEquals(1, statistics.get("paypal"));
        assertEquals(1, statistics.get("cash"));
    }
    
    //TEST SORT BY COUNT DESCENDING
    @Test
    void testSortByCountDescending() {
        Map<String, Long> statistics = new HashMap<>();
        statistics.put("A", 1L);
        statistics.put("B", 3L);
        statistics.put("C", 2L);
        
        Map<String, Long> sorted = calculator.sortByCountDescending(statistics);
        
        List<Map.Entry<String, Long>> entries = new ArrayList<>(sorted.entrySet());
        assertEquals("B", entries.get(0).getKey());
        assertEquals(3L, entries.get(0).getValue());
        assertEquals("C", entries.get(1).getKey());
        assertEquals(2L, entries.get(1).getValue());
        assertEquals("A", entries.get(2).getKey());
        assertEquals(1L, entries.get(2).getValue());
    }
    
    //TEST EMPTY CATEGORIES
    @Test
    void testCalculateStatisticsWithEmptyCategories() {
        orders.add(new Order("ORD005", "CLI004", LocalDate.of(2024, 1, 19), 
                            "completed", "", 500.00, "credit_card"));
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "categories");
        
        assertFalse(statistics.containsKey(""));
    }
    
    //TEST NULL VALUE
    @Test
    void testCalculateStatisticsWithNullValue() {
        orders.add(new Order("ORD005", "CLI004", LocalDate.of(2024, 1, 19), 
                            "completed", null, 500.00, "credit_card"));
        Map<String, Long> statistics = calculator.calculateStatistics(orders, "categories");
        
        assertFalse(statistics.containsKey("null"));
    }
}

