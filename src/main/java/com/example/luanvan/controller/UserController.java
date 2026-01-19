package com.example.luanvan.controller;

import com.example.luanvan.dto.request.ChangePasswordRequest;
import com.example.luanvan.dto.request.UpdateUserRequestDTO;
import com.example.luanvan.dto.response.AdminUsersResponseDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.UserResponseDTO;
import com.example.luanvan.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @GetMapping("/users")
    public ResponseEntity<?> getUser(@AuthenticationPrincipal Jwt jwt) {
        try{
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            UserResponseDTO data=userService.getUser(userId);
            ApiResponse<UserResponseDTO> response=ApiResponse.success(data,"Thành Công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("/users")
    public ResponseEntity<?> updateUser(@AuthenticationPrincipal Jwt jwt, @RequestBody UpdateUserRequestDTO request) {
        try{
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            UserResponseDTO data=userService.updateUser(request,userId);
            ApiResponse<UserResponseDTO> response=ApiResponse.success(data,"Chỉnh Sửa Thông Tin Cá Nhân Thành Công");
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
    @PutMapping("/users/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request,@AuthenticationPrincipal Jwt jwt) {
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            userService.changePassword(userId,request);
            return ResponseEntity.ok("Đổi mật khẩu thành công");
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
    @GetMapping("/admin/users")
    public ResponseEntity<?> getUsersForAdmin() {
        List<AdminUsersResponseDTO> data=userService.getUsersForAdmin();
        return ResponseEntity.ok(data);
    }
    @PutMapping("/admin/users/{id}/lock")
    public ResponseEntity<?> lockUser(@PathVariable Integer id) {
        try {
            AdminUsersResponseDTO data= userService.lockAccount(id);
            ApiResponse<AdminUsersResponseDTO> response=ApiResponse.success(data,"Khóa tài khoản thành công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }
    @PutMapping("/admin/users/{id}/unlock")
    public ResponseEntity<?> unLockUser(@PathVariable Integer id) {
        try {
            AdminUsersResponseDTO data= userService.unLockAccount(id);
            ApiResponse<AdminUsersResponseDTO> response=ApiResponse.success(data,"Mở khóa tài khoản thành công");
            return ResponseEntity.ok(response);
        }
        catch (NoSuchElementException e){
            ApiResponse<?> response=ApiResponse.error(e.getMessage());
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }
    }
}
