package com.example.retailorder.controller;

import com.example.retailorder.dto.CategoryRevenueDto;
import com.example.retailorder.dto.CustomerPurchaseDto;
import com.example.retailorder.dto.SalesReportDto;
import com.example.retailorder.dto.TopProductDto;
import com.example.retailorder.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    // Constructor-based dependency injection
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public ResponseEntity<SalesReportDto> getSalesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(reportService.getSalesReport(from, to));
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<TopProductDto>> getTopProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reportService.getTopProducts(limit));
    }

    @GetMapping("/customer/{customerId}/purchases")
    public ResponseEntity<List<CustomerPurchaseDto>> getCustomerPurchases(@PathVariable Long customerId) {
        return ResponseEntity.ok(reportService.getCustomerPurchases(customerId));
    }

    @GetMapping("/revenue-by-category")
    public ResponseEntity<List<CategoryRevenueDto>> getRevenueByCategory() {
        return ResponseEntity.ok(reportService.getRevenueByCategory());
    }
}
