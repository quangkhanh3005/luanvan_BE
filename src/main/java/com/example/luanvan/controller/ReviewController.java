package com.example.luanvan.controller;

import com.example.luanvan.dto.request.CreateReviewRequestDTO;
import com.example.luanvan.dto.request.OrderCheckoutResponseDTO;
import com.example.luanvan.dto.response.ApiResponse;
import com.example.luanvan.dto.response.ReviewResponseDTO;
import com.example.luanvan.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    public final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    @GetMapping("/products/{id}")
    public ResponseEntity<?> getReviewProduct(@PathVariable int id) {
        List<ReviewResponseDTO> data=reviewService.getReviewsByProductId(id);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
    @PostMapping("/{id}")
    public ResponseEntity<?> createReview(@PathVariable int id, @RequestBody CreateReviewRequestDTO review, @AuthenticationPrincipal Jwt jwt){
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            ReviewResponseDTO data=reviewService.create(userId,review,id);
            ApiResponse<ReviewResponseDTO> response=ApiResponse.success(data,"Đánh giá thành công");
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
    @PutMapping("{id}")
    public ResponseEntity<?> updateReview(@PathVariable int id, @RequestBody CreateReviewRequestDTO review, @AuthenticationPrincipal Jwt jwt){
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            ReviewResponseDTO data=reviewService.update(userId,id,review);
            ApiResponse<ReviewResponseDTO> response=ApiResponse.success(data,"Sửa đánh giá thành công");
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
    @DeleteMapping("{id}")
    public ResponseEntity<?> deleteReview(@PathVariable int id, @AuthenticationPrincipal Jwt jwt){
        try {
            int userId = Integer.parseInt(jwt.getClaim("userId").toString());
            reviewService.delete(userId,id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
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
