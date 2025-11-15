package com.orders.statistics.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.orders.statistics.model.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

 //parser json files with support for streaming reading 
public class JsonParser {
    private final ObjectMapper objectMapper;

    public JsonParser() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    //parses json file and returns a list of orders
    public List<Order> parseFile(Path filePath) throws IOException {
        List<Order> orders = new ArrayList<>();
        
        // reads file line by line
        try (Stream<String> lines = Files.lines(filePath)) {
            String content = lines.collect(java.util.stream.Collectors.joining("\n"));
            
            // parses json array
            if (content.trim().startsWith("[")) {
                Order[] ordersArray = objectMapper.readValue(content, Order[].class);
                orders = List.of(ordersArray);
            } else {
                // in case of asingle object
                Order order = objectMapper.readValue(content, Order.class);
                orders.add(order);
            }
        }
        return orders;
    }
}

