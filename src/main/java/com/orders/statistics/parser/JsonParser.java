package com.orders.statistics.parser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.orders.statistics.model.Order;

//parser json files with support for streaming reading 
public class JsonParser {
    private final ObjectMapper objectMapper;
    private final JsonFactory jsonFactory;

    public JsonParser() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.jsonFactory = objectMapper.getFactory();
    }

    //parses json file using streaming to avoid loading entire file into memory
    public List<Order> parseFile(Path filePath) throws IOException {
        if (!Files.exists(filePath)) {
            throw new IOException("File does not exist: " + filePath);
        }
        
        if (!Files.isRegularFile(filePath)) {
            throw new IOException("Path is not a regular file: " + filePath);
        }
        
        List<Order> orders = new ArrayList<>();
        
        //streaming parsing using MappingIterator to avoid OutOfMemoryError
        try (InputStream inputStream = Files.newInputStream(filePath)) {
            JsonToken firstToken = determineJsonType(inputStream);
            
            try (InputStream parseStream = Files.newInputStream(filePath)) {
                if (firstToken == JsonToken.START_ARRAY) {
                    //parse array using streaming
                    try (MappingIterator<Order> iterator = objectMapper.readerFor(Order.class)
                            .readValues(parseStream)) {
                        
                        while (iterator.hasNext()) {
                            Order order = iterator.next();
                            validateOrder(order, filePath);
                            orders.add(order);
                        }
                    }
                } else {
                    //parse single object
                    Order order = objectMapper.readValue(parseStream, Order.class);
                    validateOrder(order, filePath);
                    orders.add(order);
                }
            }
        }
        
        return orders;
    }
    
    //determines json type (array or object) using streaming
    private JsonToken determineJsonType(InputStream inputStream) throws IOException {
        try (com.fasterxml.jackson.core.JsonParser parser = jsonFactory.createParser(inputStream)) {
            JsonToken token = parser.nextToken();
            if (token == null) {
                throw new IOException("Empty JSON file");
            }
            return token;
        }
    }
    
    //validates order data
    private void validateOrder(Order order, Path filePath) throws IOException {
        if (order == null) {
            throw new IOException("Null order found in file: " + filePath);
        }
        
        if (order.getId() == null || order.getId().trim().isEmpty()) {
            throw new IOException("Order with missing or empty ID found in file: " + filePath);
        }
    }
}

