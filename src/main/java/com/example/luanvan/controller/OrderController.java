package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CheckOutRequestDTO;
import com.example.luanvan.dto.request.OrderCheckoutResponseDTO;
import com.example.luanvan.dto.response.AdminOrderResponseDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.CheckOutResponseDTO;
import com.example.luanvan.dto.response.OrderResponseDTO;
import com.example.luanvan.enums.OrderStatus;
import com.example.luanvan.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    @GetMapping("/orders/checkout")
    public ResponseEntity<?> getCheckOut(@AuthenticationPrincipal Jwt jwt) {
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            CheckOutResponseDTO data = orderService.getCheckOut(userId);
            ApiResponse<CheckOutResponseDTO> response=ApiResponse.success(data,"Thành Công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@AuthenticationPrincipal Jwt jwt, @RequestBody CheckOutRequestDTO request){
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            OrderCheckoutResponseDTO data = orderService.createOrder(request,userId);
            ApiResponse<OrderCheckoutResponseDTO> response=ApiResponse.success(data,"Thanh Toán Thành Công");
            return ResponseEntity.ok(response);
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
    @GetMapping("/user/orders")
    public ResponseEntity<?> getAllOrdersUser(@AuthenticationPrincipal Jwt jwt){
            try {
                int userId = Integer.parseInt(jwt.getClaim("userId").toString());
                List<OrderResponseDTO> data=orderService.getAllOrdersByUser(userId);
                ApiResponse<List<OrderResponseDTO>> response=ApiResponse.success(data,"Thành Công");
                return ResponseEntity.ok(response);
            }
            catch (NoSuchElementException e){
                ApiResponse<?> response=ApiResponse.error(e.getMessage());
                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }
    }
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<?> getOrderById(@PathVariable("orderId") int orderId,@AuthenticationPrincipal Jwt jwt) {
        try {
            Integer userId = Integer.parseInt(jwt.getClaim("userId").toString());
            OrderResponseDTO data = orderService.getOrderById(orderId,userId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành Công");
            return ResponseEntity.ok(response);
        }catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
        catch (RuntimeException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.FORBIDDEN);
        }
    }
    @GetMapping("/admin/orders")
    public ResponseEntity<?> getAllOrdersAdmin(@RequestParam(required = false) OrderStatus status){
        List<AdminOrderResponseDTO> data=orderService.getOrdersForAdmin(status);
        return ResponseEntity.ok(data);
    }
    @PutMapping("/admin/orders/{id}/confirm")
    public ResponseEntity<?> confirmOrder(@PathVariable("id") int orderId){
        try{
            OrderResponseDTO data = orderService.confirmOrder(orderId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành công");
            return ResponseEntity.ok(response);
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
    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable("id") int orderId, @AuthenticationPrincipal Jwt jwt){
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            OrderResponseDTO data= orderService.cancelOrder(orderId,userId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành công");
            return ResponseEntity.ok(response);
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
    @PutMapping("/admin/orders/{id}/ship")
    public ResponseEntity<?> shipOrder(@PathVariable("id") int orderId){
        try{
            OrderResponseDTO data = orderService.shipOrder(orderId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành công");
            return ResponseEntity.ok(response);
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

    @PutMapping("admin/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrderAdmin(@PathVariable("id") int orderId){
        try {
            OrderResponseDTO data= orderService.cancelOrderAdmin(orderId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành công");
            return ResponseEntity.ok(response);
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
    @PutMapping("/admin/orders/{id}/complete")
    public ResponseEntity<?> completeOrder(@PathVariable("id") int orderId){
        try{
            OrderResponseDTO data = orderService.completeOrder(orderId);
            ApiResponse<OrderResponseDTO> response=ApiResponse.success(data,"Thành công");
            return ResponseEntity.ok(response);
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
}
