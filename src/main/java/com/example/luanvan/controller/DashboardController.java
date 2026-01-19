package com.example.luanvan.controller;

import com.example.luanvan.dto.response.*;
import com.example.luanvan.service.DashBoardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {
    private final DashBoardService dashBoardService;

    public DashboardController(DashBoardService dashBoardService) {
        this.dashBoardService = dashBoardService;
    }
    @GetMapping("/summary")
    public ResponseEntity<?> dashboard() {
        DashBoardSummaryResponse data=dashBoardService.getDashBoardSummary();
        return ResponseEntity.ok(data);
    }
    @GetMapping("/revenue-year")
    public ResponseEntity<?> revenueYear() {
        DashBoardRevenueYear data=dashBoardService.getDashBoardRevenueYear();
        return ResponseEntity.ok(data);
    }
    @GetMapping("/top-seller")
    public ResponseEntity<?> topSeller() {
        List<TopProductSeller> data=dashBoardService.getTopProductSeller();
        return ResponseEntity.ok(data);
    }
    @GetMapping("/order-status")
    public ResponseEntity<?> countOrderStatus() {
        List<DashBoardOrderStatus> data=dashBoardService.getDashBoardOrderStatus();
        return ResponseEntity.ok(data);
    }
    @GetMapping("/top-user")
    public ResponseEntity<?> topUser() {
        List<TopUserDTO> data=dashBoardService.getTopUser();
        return ResponseEntity.ok(data);
    }
}
