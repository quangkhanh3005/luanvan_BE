package com.example.luanvan.service;

import com.example.luanvan.dto.response.*;
import com.example.luanvan.enums.OrderStatus;
import com.example.luanvan.enums.UserRole;
import com.example.luanvan.repository.OrderRepository;
import com.example.luanvan.repository.ProductRepository;
import com.example.luanvan.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DashBoardService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public DashBoardService(OrderRepository orderRepository, UserRepository userRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }
    public DashBoardSummaryResponse getDashBoardSummary() {
        DashBoardSummaryResponse response = new DashBoardSummaryResponse();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayStart = now.toLocalDate().atStartOfDay();
        LocalDateTime dayEnd = dayStart.plusDays(1);
        int revenueToday=0;
        if(orderRepository.getRevenue(dayStart,dayEnd)!=null){
            revenueToday=orderRepository.getRevenue(dayStart,dayEnd);
        }
        response.setRevenueToday(revenueToday);

        int totalRevenue=0;
        if(orderRepository.getTotalRevenue()!=null){
            totalRevenue=orderRepository.getTotalRevenue();
        };
        response.setTotalRevenue(totalRevenue);
        long totalProduct=  productRepository.count();
        long totalUser=  userRepository.countByRole(UserRole.USER);
        long totalOrder= orderRepository.count();
        long totalOrderPending=orderRepository.countByOrderStatus(OrderStatus.PENDING);
        response.setTotalProducts(totalProduct);
        response.setTotalUsers(totalUser);
        response.setTotalOrders(totalOrder);
        response.setTotalOrdersPending(totalOrderPending);
        return response;
    }
    public DashBoardRevenueYear getDashBoardRevenueYear() {
        LocalDateTime now = LocalDateTime.now();
        int year = now.getYear();
        List<RevenueMonth> revenueMonths = new ArrayList<>();
        List<RevenueMonth> revenueMonthsYear = orderRepository.getRevenueMonthByYear(year);
        for (int i = 1; i <= 12; i++) {
            RevenueMonth revenueMonth = new RevenueMonth();
            boolean check = false;
            for (RevenueMonth revenueMonthYear : revenueMonthsYear) {
                if (revenueMonthYear.getMonth() == i) {
                    revenueMonth = revenueMonthYear;
                    check = true;
                    break;
                }
            }
            if (!check) {
                int month = i;
                long revenue = 0;
                revenueMonth.setMonth(month);
                revenueMonth.setRevenue(revenue);
            }
            revenueMonths.add(revenueMonth);
        }
        DashBoardRevenueYear revenueYear = new DashBoardRevenueYear();
        revenueYear.setYear(year);
        revenueYear.setMonths(revenueMonths);
        return revenueYear;
    }
    public List<TopProductSeller> getTopProductSeller() {
        List<TopProductSeller> topProductSellerList = new ArrayList<>();
        Pageable pageable= PageRequest.of(0, 10);
        List<ProductSeller> productSellerList = productRepository.getTopSellers(pageable);
        if (productSellerList != null && !productSellerList.isEmpty()) {
            for (ProductSeller productSeller : productSellerList) {
                TopProductSeller topProductSeller = new TopProductSeller();
                topProductSeller.setId(productSeller.getProduct().getId());
                topProductSeller.setName(productSeller.getProduct().getName());
                topProductSeller.setTotalSold(productSeller.getTotalSold());
                topProductSeller.setPrice(productSeller.getProduct().getPrice());
                topProductSeller.setImage(productSeller.getProduct().getImages().get(0).getImageUrl());
                topProductSellerList.add(topProductSeller);
            }
        }
        return topProductSellerList;
    }
    public List<DashBoardOrderStatus> getDashBoardOrderStatus() {
        return orderRepository.getTotalOrderForOrderStatus();
    }

    public List<TopUserDTO> getTopUser() {
        Pageable pageable= PageRequest.of(0, 5);
        List<TopUserDTO> topUserDTOList = new ArrayList<>();
        topUserDTOList=orderRepository.getTopUser(pageable);
        return topUserDTOList;
    }
}
