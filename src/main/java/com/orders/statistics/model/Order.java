package com.orders.statistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

//order
public class Order {
    private String id;
    
    @JsonProperty("client_id")
    private String clientId;
    
    @JsonProperty("order_date")
    private LocalDate orderDate;
    
    private String status;
    
    private String categories; 
    
    private Double amount;
    
    @JsonProperty("payment_method")
    private String paymentMethod;

    public Order() {
    }

    public Order(String id, String clientId, LocalDate orderDate, String status, 
        String categories, Double amount, String paymentMethod) {
        this.id = id;
        this.clientId = clientId;
        this.orderDate = orderDate;
        this.status = status;
        this.categories = categories;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCategories() {
        return categories;
    }

    public void setCategories(String categories) {
        this.categories = categories;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}

