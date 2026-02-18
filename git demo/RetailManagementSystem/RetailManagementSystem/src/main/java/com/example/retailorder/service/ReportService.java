package com.example.retailorder.service;

import com.example.retailorder.dto.*;
import com.example.retailorder.exception.ResourceNotFoundException;
import com.example.retailorder.model.Customer;
import com.example.retailorder.model.Order;
import com.example.retailorder.model.OrderItem;
import com.example.retailorder.repository.CustomerRepository;
import com.example.retailorder.repository.OrderItemRepository;
import com.example.retailorder.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;

    // Constructor-based dependency injection
    public ReportService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
    }

    public SalesReportDto getSalesReport(LocalDate fromDate, LocalDate toDate) {
        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to = toDate.atTime(LocalTime.MAX);

        List<Order> orders = orderRepository.findByOrderDateBetween(from, to);

        // Filter out cancelled orders for revenue calculation
        List<Order> validOrders = orders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .collect(Collectors.toList());

        long totalOrders = validOrders.size();
        BigDecimal totalRevenue = validOrders.stream()
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal averageOrderValue = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new SalesReportDto(totalOrders, totalRevenue, averageOrderValue);
    }

    public List<TopProductDto> getTopProducts(int limit) {
        List<Object[]> results = orderItemRepository.findTopSellingProducts();
        List<TopProductDto> topProducts = new ArrayList<>();

        int count = 0;
        for (Object[] row : results) {
            if (count >= limit)
                break;
            String productName = (String) row[0];
            Long totalQuantity = (Long) row[1];
            BigDecimal totalRevenue = (BigDecimal) row[2];
            topProducts.add(new TopProductDto(productName, totalQuantity, totalRevenue));
            count++;
        }
        return topProducts;
    }

    public List<CustomerPurchaseDto> getCustomerPurchases(Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        // ✅ FIXED HERE
        List<Order> orders = orderRepository.findByCustomer_Id(customerId);

        List<CustomerPurchaseDto> purchases = new ArrayList<>();

        for (Order order : orders) {
            List<CustomerPurchaseDto.PurchaseItemDto> items = new ArrayList<>();

            for (OrderItem oi : order.getOrderItems()) {
                items.add(new CustomerPurchaseDto.PurchaseItemDto(
                        oi.getProduct().getName(),
                        oi.getQuantity(),
                        oi.getUnitPrice(),
                        oi.getLineTotal()
                ));
            }

            purchases.add(new CustomerPurchaseDto(
                    order.getOrderNumber(),
                    order.getOrderDate(),
                    order.getTotalAmount(),
                    order.getStatus(),
                    items
            ));
        }

        return purchases;
    }

    public List<CategoryRevenueDto> getRevenueByCategory() {
        List<Object[]> results = orderItemRepository.findRevenueByCategory();
        List<CategoryRevenueDto> revenues = new ArrayList<>();

        for (Object[] row : results) {
            String categoryName = (String) row[0];
            BigDecimal totalRevenue = (BigDecimal) row[1];
            revenues.add(new CategoryRevenueDto(categoryName, totalRevenue));
        }
        return revenues;
    }
}
