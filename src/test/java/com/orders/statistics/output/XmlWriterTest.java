package com.orders.statistics.output;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class XmlWriterTest {
    
    private XmlWriter writer;
    
    @BeforeEach
    void setUp() {
        writer = new XmlWriter();
    }
    
    @TempDir
    Path tempDir;
    
    @Test
    void testWriteStatisticsBasic() throws IOException {
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("completed", 5L);
        statistics.put("pending", 3L);
        statistics.put("cancelled", 1L);
        
        Path outputFile = tempDir.resolve("test_output.xml");
        writer.writeStatistics(statistics, outputFile);
        
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        
        assertTrue(content.contains("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertTrue(content.contains("<statistics>"));
        assertTrue(content.contains("</statistics>"));
        assertTrue(content.contains("<value>completed</value>"));
        assertTrue(content.contains("<count>5</count>"));
        assertTrue(content.contains("<value>pending</value>"));
        assertTrue(content.contains("<count>3</count>"));
        assertTrue(content.contains("<value>cancelled</value>"));
        assertTrue(content.contains("<count>1</count>"));
    }
    
    @Test
    void testWriteStatisticsWithXmlEscaping() throws IOException {
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("A & B", 2L);
        statistics.put("X < Y", 1L);
        statistics.put("Z > W", 3L);
        statistics.put("Quote \"test\"", 1L);
        statistics.put("Apostrophe 'test'", 1L);
        
        Path outputFile = tempDir.resolve("test_escaping.xml");
        writer.writeStatistics(statistics, outputFile);
        
        String content = Files.readString(outputFile);
        
        // Check that special characters are properly escaped
        assertTrue(content.contains("&amp;"), "Should escape &");
        assertTrue(content.contains("&lt;"), "Should escape <");
        assertTrue(content.contains("&gt;"), "Should escape >");
        assertTrue(content.contains("&quot;"), "Should escape \"");
        assertTrue(content.contains("&apos;"), "Should escape '");
        
        // Verify original characters are not present
        assertFalse(content.contains("A & B"), "Should not contain unescaped &");
        assertFalse(content.contains("X < Y"), "Should not contain unescaped <");
        assertFalse(content.contains("Z > W"), "Should not contain unescaped >");
    }
    
    @Test
    void testWriteStatisticsEmptyMap() throws IOException {
        Map<String, Long> statistics = new HashMap<>();
        
        Path outputFile = tempDir.resolve("test_empty.xml");
        writer.writeStatistics(statistics, outputFile);
        
        assertTrue(Files.exists(outputFile));
        String content = Files.readString(outputFile);
        
        assertTrue(content.contains("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertTrue(content.contains("<statistics>"));
        assertTrue(content.contains("</statistics>"));
        // Should not contain any <item> tags
        assertFalse(content.contains("<item>"));
    }
    
    @Test
    void testWriteStatisticsSingleItem() throws IOException {
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("single", 100L);
        
        Path outputFile = tempDir.resolve("test_single.xml");
        writer.writeStatistics(statistics, outputFile);
        
        String content = Files.readString(outputFile);
        
        assertTrue(content.contains("<value>single</value>"));
        assertTrue(content.contains("<count>100</count>"));
        
        // Count occurrences of <item> to ensure only one
        long itemCount = content.lines()
                .filter(line -> line.contains("<item>"))
                .count();
        assertEquals(1, itemCount, "Should contain exactly one item");
    }
    
    @Test
    void testWriteStatisticsLargeNumbers() throws IOException {
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("large", 999999999L);
        statistics.put("zero", 0L);
        
        Path outputFile = tempDir.resolve("test_large.xml");
        writer.writeStatistics(statistics, outputFile);
        
        String content = Files.readString(outputFile);
        
        assertTrue(content.contains("<count>999999999</count>"));
        assertTrue(content.contains("<count>0</count>"));
    }
    
    @Test
    void testWriteStatisticsUnicodeCharacters() throws IOException {
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("Тест", 1L);
        statistics.put("日本語", 2L);
        statistics.put("🎉", 3L);
        
        Path outputFile = tempDir.resolve("test_unicode.xml");
        writer.writeStatistics(statistics, outputFile);
        
        String content = Files.readString(outputFile);
        
        assertTrue(content.contains("<value>Тест</value>"));
        assertTrue(content.contains("<value>日本語</value>"));
        assertTrue(content.contains("<value>🎉</value>"));
    }
    
    @Test
    void testWriteStatisticsOrderPreserved() throws IOException {
        // Use LinkedHashMap to preserve insertion order
        Map<String, Long> statistics = new LinkedHashMap<>();
        statistics.put("first", 1L);
        statistics.put("second", 2L);
        statistics.put("third", 3L);
        
        Path outputFile = tempDir.resolve("test_order.xml");
        writer.writeStatistics(statistics, outputFile);
        
        String content = Files.readString(outputFile);
        
        // Check that order is preserved
        int firstIndex = content.indexOf("<value>first</value>");
        int secondIndex = content.indexOf("<value>second</value>");
        int thirdIndex = content.indexOf("<value>third</value>");
        
        assertTrue(firstIndex < secondIndex, "First should come before second");
        assertTrue(secondIndex < thirdIndex, "Second should come before third");
    }
}

