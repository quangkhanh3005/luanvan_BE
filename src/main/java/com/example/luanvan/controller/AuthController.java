package com.example.luanvan.controller;

import com.example.luanvan.dto.request.LoginRequestDTO;
import com.example.luanvan.dto.request.RegisterRequestDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.LoginResponseDTO;
import com.example.luanvan.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        try {
            LoginResponseDTO data=userService.login(request);
            ApiResponse<LoginResponseDTO> response=ApiResponse.success(data,"Đăng Nhập Thành Công");
            return ResponseEntity.ok(response);
        }
        catch (IllegalArgumentException e) {
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO request) {
        try {
            userService.Register(request);
            ApiResponse<?> response=ApiResponse.success(null,"Đăng Ký Thành Công");
            return new ResponseEntity<>(response, HttpStatus.CREATED);
        }
        catch (IllegalArgumentException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }
    }
}
