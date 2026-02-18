package com.example.retailorder.service;

import com.example.retailorder.dto.OrderItemRequestDto;
import com.example.retailorder.dto.OrderRequestDto;
import com.example.retailorder.exception.InsufficientStockException;
import com.example.retailorder.exception.ResourceNotFoundException;
import com.example.retailorder.model.Customer;
import com.example.retailorder.model.Order;
import com.example.retailorder.model.OrderItem;
import com.example.retailorder.model.Product;
import com.example.retailorder.repository.CustomerRepository;
import com.example.retailorder.repository.OrderItemRepository;
import com.example.retailorder.repository.OrderRepository;
import com.example.retailorder.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    // Constructor-based dependency injection
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }

    public List<Order> getOrdersByCustomer(Long customerId) {
        customerRepository.findById(customerId)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));

        return orderRepository.findByCustomer_Id(customerId);
    }

    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status.toUpperCase());
    }

    @Transactional
    public Order createOrder(OrderRequestDto orderRequest) {
        // Validate customer
        Customer customer = customerRepository.findById(orderRequest.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", orderRequest.getCustomerId()));

        // Generate order number
        String orderNumber = generateOrderNumber();

        // Create order
        Order order = new Order();
        order.setOrderNumber(orderNumber);
        order.setCustomer(customer);
        order.setShippingAddress(orderRequest.getShippingAddress());
        order.setPaymentMode(orderRequest.getPaymentMode());
        order.setRemarks(orderRequest.getRemarks());
        order.setStatus("PENDING");

        // Save order first to get the ID
        order = orderRepository.save(order);

        // Process order items
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderItemRequestDto itemRequest : orderRequest.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemRequest.getProductId()));

            // Validate stock
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(product.getName(),
                        itemRequest.getQuantity(), product.getStockQuantity());
            }

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(product.getUnitPrice());
            orderItem.setLineTotal(product.getUnitPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));

            orderItems.add(orderItem);
            totalAmount = totalAmount.add(orderItem.getLineTotal());

            // Deduct stock
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
            productRepository.save(product);
        }

        // Save all order items
        orderItemRepository.saveAll(orderItems);

        // Update order total
        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);
        return orderRepository.save(order);
    }

    @Transactional
    public Order updateOrderStatus(Long id, String status) {
        Order order = getOrderById(id);
        String newStatus = status.toUpperCase();

        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    @Transactional
    public void cancelOrder(Long id) {
        Order order = getOrderById(id);

        if ("CANCELLED".equals(order.getStatus())) {
            throw new IllegalArgumentException("Order is already cancelled");
        }

        if ("DELIVERED".equals(order.getStatus())) {
            throw new IllegalArgumentException("Cannot cancel a delivered order");
        }

        // Restore stock for each order item
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(id);
        for (OrderItem item : orderItems) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    private void validateStatusTransition(String currentStatus, String newStatus) {
        switch (currentStatus) {
            case "PENDING":
                if (!"CONFIRMED".equals(newStatus) && !"CANCELLED".equals(newStatus)) {
                    throw new IllegalArgumentException(
                            "Order in PENDING status can only move to CONFIRMED or CANCELLED");
                }
                break;
            case "CONFIRMED":
                if (!"SHIPPED".equals(newStatus) && !"CANCELLED".equals(newStatus)) {
                    throw new IllegalArgumentException(
                            "Order in CONFIRMED status can only move to SHIPPED or CANCELLED");
                }
                break;
            case "SHIPPED":
                if (!"DELIVERED".equals(newStatus)) {
                    throw new IllegalArgumentException("Order in SHIPPED status can only move to DELIVERED");
                }
                break;
            case "DELIVERED":
                throw new IllegalArgumentException("Order in DELIVERED status cannot be changed");
            case "CANCELLED":
                throw new IllegalArgumentException("Order in CANCELLED status cannot be changed");
            default:
                throw new IllegalArgumentException("Invalid current status: " + currentStatus);
        }
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = orderRepository.count() + 1;
        return "ORD-" + timestamp + String.format("%04d", count);
    }
}
