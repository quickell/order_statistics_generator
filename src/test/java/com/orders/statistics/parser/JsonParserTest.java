package com.orders.statistics.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.orders.statistics.model.Order;

class JsonParserTest {
    
    private JsonParser parser;
    
    @BeforeEach
    @SuppressWarnings("unused")
    void setUp() {
        parser = new JsonParser();
    }
    
    @TempDir
    Path tempDir; 
    
    //TEST SINGLE ORDER
    @Test
    void testParseSingleOrder() throws IOException {
        String json = """
            {
              "id": "ORD001",
              "client_id": "CLI001",
              "order_date": "2025-01-15",
              "status": "completed",
              "categories": "Electronics, Computers",
              "amount": 1500.50,
              "payment_method": "credit_card"
            }
            """;
        
        Path file = tempDir.resolve("order.json");
        Files.writeString(file, json);
        
        List<Order> orders = parser.parseFile(file);
        
        assertEquals(1, orders.size());
        Order order = orders.get(0);
        assertEquals("ORD001", order.getId());
        assertEquals("CLI001", order.getClientId());
        assertEquals(LocalDate.of(2025, 1, 15), order.getOrderDate());
        assertEquals("completed", order.getStatus());
        assertEquals("Electronics, Computers", order.getCategories());
        assertEquals(1500.50, order.getAmount());
        assertEquals("credit_card", order.getPaymentMethod());
    }
    
    //TEST MULTIPLE ORDERS
    @Test
    void testParseMultipleOrders() throws IOException {
        String json = """
            [
              {
                "id": "ORD001",
                "client_id": "CLI001",
                "order_date": "2025-01-15",
                "status": "completed",
                "categories": "Electronics",
                "amount": 1500.50,
                "payment_method": "credit_card"
              },
              {
                "id": "ORD002",
                "client_id": "CLI002",
                "order_date": "2025-01-16",
                "status": "pending",
                "categories": "Books, Education",
                "amount": 250.00,
                "payment_method": "paypal"
              }
            ]
            """;
        
        Path file = tempDir.resolve("orders.json");
        Files.writeString(file, json);
        
        List<Order> orders = parser.parseFile(file);
        
        assertEquals(2, orders.size());
        assertEquals("ORD001", orders.get(0).getId());
        assertEquals("ORD002", orders.get(1).getId());
    }
    
    //TEST EMPTY FILE
    @Test
    void testParseEmptyFile() throws IOException {
        Path file = tempDir.resolve("empty.json");
        Files.writeString(file, "");
        
        IOException thrown = assertThrows(IOException.class, () -> parser.parseFile(file));
        assertNotNull(thrown);
    }
    
    //TEST VALIDATION - MISSING ID
    @Test
    void testParseOrderWithMissingId() throws IOException {
        String json = """
            {
              "client_id": "CLI001",
              "order_date": "2025-01-15",
              "status": "completed",
              "categories": "Electronics",
              "amount": 1500.50,
              "payment_method": "credit_card"
            }
            """;
        
        Path file = tempDir.resolve("no_id.json");
        Files.writeString(file, json);
        
        IOException thrown = assertThrows(IOException.class, () -> parser.parseFile(file));
        assertTrue(thrown.getMessage().contains("missing or empty ID"));
    }
    
    //TEST VALIDATION - EMPTY ID
    @Test
    void testParseOrderWithEmptyId() throws IOException {
        String json = """
            {
              "id": "",
              "client_id": "CLI001",
              "order_date": "2025-01-15",
              "status": "completed",
              "categories": "Electronics",
              "amount": 1500.50,
              "payment_method": "credit_card"
            }
            """;
        
        Path file = tempDir.resolve("empty_id.json");
        Files.writeString(file, json);
        
        IOException thrown = assertThrows(IOException.class, () -> parser.parseFile(file));
        assertTrue(thrown.getMessage().contains("missing or empty ID"));
    }
    
    //TEST VALIDATION - NULL ID
    @Test
    void testParseOrderWithNullId() throws IOException {
        String json = """
            {
              "id": null,
              "client_id": "CLI001",
              "order_date": "2025-01-15",
              "status": "completed",
              "categories": "Electronics",
              "amount": 1500.50,
              "payment_method": "credit_card"
            }
            """;
        
        Path file = tempDir.resolve("null_id.json");
        Files.writeString(file, json);
        
        IOException thrown = assertThrows(IOException.class, () -> parser.parseFile(file));
        assertTrue(thrown.getMessage().contains("missing or empty ID"));
    }
    
    //TEST FILE NOT EXISTS
    @Test
    void testParseNonExistentFile() {
        Path file = tempDir.resolve("nonexistent.json");
        
        IOException thrown = assertThrows(IOException.class, () -> parser.parseFile(file));
        assertTrue(thrown.getMessage().contains("does not exist"));
    }
    
    //TEST LARGE ARRAY (streaming capability)
    @Test
    void testParseLargeArray() throws IOException {
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 1; i <= 1000; i++) {
            if (i > 1) json.append(",\n");
            json.append(String.format("""
                {
                  "id": "ORD%04d",
                  "client_id": "CLI%04d",
                  "order_date": "2025-01-15",
                  "status": "completed",
                  "categories": "Electronics",
                  "amount": %d.50,
                  "payment_method": "credit_card"
                }""", i, i, i));
        }
        json.append("\n]");
        
        Path file = tempDir.resolve("large.json");
        Files.writeString(file, json.toString());
        
        List<Order> orders = parser.parseFile(file);
        
        assertEquals(1000, orders.size());
        assertEquals("ORD0001", orders.get(0).getId());
        assertEquals("ORD1000", orders.get(999).getId());
    }
}

