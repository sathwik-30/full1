package com.example.retailorder.dto;

import java.util.List;

public class OrderRequestDto {

    private Long customerId;
    private String shippingAddress;
    private String paymentMode;
    private String remarks;
    private List<OrderItemRequestDto> items;

    // Constructors
    public OrderRequestDto() {
    }

    public OrderRequestDto(Long customerId, String shippingAddress, String paymentMode,
            String remarks, List<OrderItemRequestDto> items) {
        this.customerId = customerId;
        this.shippingAddress = shippingAddress;
        this.paymentMode = paymentMode;
        this.remarks = remarks;
        this.items = items;
    }

    // Getters and Setters
    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public List<OrderItemRequestDto> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequestDto> items) {
        this.items = items;
    }
}
