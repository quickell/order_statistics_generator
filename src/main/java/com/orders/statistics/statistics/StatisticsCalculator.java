package com.orders.statistics.statistics;

import com.orders.statistics.model.Order;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

//calculator for statistics by attributes of orders supports working with multiple values (categories separated by ,)
public class StatisticsCalculator {
    //calculates statistics by the specified attribute
    public Map<String, Long> calculateStatistics(List<Order> orders, String attributeName) {
        Map<String, Long> statistics = new HashMap<>();
        
        for (Order order : orders) {
            Object value = getAttributeValue(order, attributeName);
            if (value != null) {
                // if the attribute has multiple values separated by ,
                if (value instanceof String stringValue && stringValue.contains(",")) {
                    String[] values = stringValue.split(",");
                    for (String val : values) {
                        String trimmed = val.trim();
                        if (!trimmed.isEmpty()) {
                            statistics.merge(trimmed, 1L, Long::sum);
                        }
                    }
                } else {
                    // single
                    String stringValue = value.toString();
                    if (!stringValue.isEmpty()) {
                        statistics.merge(stringValue, 1L, Long::sum);
                    }
                }
            }
        }
        
        return statistics;
    }
    
    //gets the value of the attribute from the order object using reflection
    private Object getAttributeValue(Order order, String attributeName) {
        try {
            // converts snake_case to camelCase for method names
            String methodName = toCamelCase("get", attributeName);
            Method method = Order.class.getMethod(methodName);
            return method.invoke(order);
        } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
            // if method not found try to get the value directly through the field
            try {
                String fieldName = toCamelCase("", attributeName);
                java.lang.reflect.Field field = Order.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(order);
            } catch (NoSuchFieldException | IllegalAccessException ex) {
                throw new IllegalArgumentException("Атрибут '" + attributeName + "' не знайдено", ex);
            }
        }
    }
    //snake_case to cameLCase (for method names and field names)
    private String toCamelCase(String prefix, String name) {
        String[] parts = name.split("_");
        StringBuilder result = new StringBuilder(prefix);
        
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (i == 0 && prefix.isEmpty()) {
                result.append(part);
            } else {
                result.append(Character.toUpperCase(part.charAt(0)))
                .append(part.substring(1));
            }
        }
        
        return result.toString();
    }
    //sort
    public Map<String, Long> sortByCountDescending(Map<String, Long> statistics) {
        return statistics.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}

