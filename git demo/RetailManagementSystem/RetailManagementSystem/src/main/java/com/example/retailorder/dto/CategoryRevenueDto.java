package com.example.retailorder.dto;

import java.math.BigDecimal;

public class CategoryRevenueDto {

    private String categoryName;
    private BigDecimal totalRevenue;

    // Constructors
    public CategoryRevenueDto() {
    }

    public CategoryRevenueDto(String categoryName, BigDecimal totalRevenue) {
        this.categoryName = categoryName;
        this.totalRevenue = totalRevenue;
    }

    // Getters and Setters
    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(BigDecimal totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}
