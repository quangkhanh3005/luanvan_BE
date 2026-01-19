package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CheckOutRequestDTO;
import com.example.luanvan.dto.request.OrderCheckoutResponseDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.service.OrderService;
import com.example.luanvan.service.VNPayService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/payment")
public class VNPayController {
    private final VNPayService vnPayService;
    private final OrderService orderService;

    public VNPayController(VNPayService vnPayService, OrderService orderService) {
        this.vnPayService = vnPayService;
        this.orderService = orderService;
    }
    @PostMapping("vnpay/create")
    public ResponseEntity<?> createPaymentVNPay(HttpServletRequest request, @RequestBody CheckOutRequestDTO checkoutRequestDTO, @AuthenticationPrincipal Jwt jwt) throws Exception {
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            OrderCheckoutResponseDTO order= orderService.createOrderByVNPay(checkoutRequestDTO, userId);
            String vnpayUrl=vnPayService.createPaymentUrl(order.getTotalPrice(),order.getOrderId(),request);
            return ResponseEntity.ok(vnpayUrl);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (IllegalArgumentException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

    }
    @GetMapping("vnpay/return")
    public ResponseEntity<?> returnVNPay(@RequestParam Map<String,String> params){
        try {
            if(!vnPayService.checkSum(params)){
                ApiResponse<?> response=ApiResponse.error("Sai chữ ký");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
            String order=params.get("vnp_TxnRef");
            int orderId = Integer.parseInt(order);
            String responseCode=params.get("vnp_ResponseCode");
            if (responseCode.equals("00")) {
                orderService.changeStatusByPayment(orderId,true);
                ApiResponse<?> response=ApiResponse.success(null,"Thanh Toán Thành Công");
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            else  {
                orderService.changeStatusByPayment(orderId,false);
                ApiResponse<?> response=ApiResponse.error("Thanh Toán Thất Bại");
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }
}
