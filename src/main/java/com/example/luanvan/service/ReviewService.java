package com.example.luanvan.service;

import com.example.luanvan.dto.request.CreateReviewRequestDTO;
import com.example.luanvan.dto.response.ReviewResponseDTO;
import com.example.luanvan.entity.Product;
import com.example.luanvan.entity.Review;
import com.example.luanvan.entity.User;
import com.example.luanvan.enums.UserRole;
import com.example.luanvan.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository, ProductRepository productRepository, OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    public ReviewResponseDTO create(int userId, CreateReviewRequestDTO request, int productId) {
        User user = userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy người dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Product product = productRepository.findById(productId).orElseThrow(()->new NoSuchElementException("Không tìm thấy sản phẩm"));
        boolean check= orderRepository.existsCompletedOrderAndProduct(userId, product.getId());
        if(!check){
            throw new IllegalArgumentException("Bạn cần mua sản phẩm này để được đánh giá");
        }
        boolean checkReviewed=reviewRepository.existsByProductIdAndUserId(product.getId(), user.getId());
        if(checkReviewed){
            throw new IllegalArgumentException("Bạn đã đánh giá sản phẩm này rồi");
        }
        if (request.getRating()==null){
            throw new IllegalArgumentException("Vui lòng chấm sao đánh giá");
        }
        if (request.getRating()<1 || request.getRating()>5){
            throw new IllegalArgumentException("Vui lòng chấm sao từ 1 đến 5 sao");
        }
        if(request.getComment()==null||request.getComment().isEmpty()){
            throw new IllegalArgumentException("Vui lòng nhập cảm nghĩ của bạn");
        }
        Review review = new Review();
        review.setUser(user);
        review.setProduct(product);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setCreatedAt(LocalDateTime.now());
        review=reviewRepository.save(review);
        ReviewResponseDTO reviewResponseDTO = new ReviewResponseDTO();
        reviewResponseDTO.setComment(review.getComment());
        reviewResponseDTO.setRating(review.getRating());
        reviewResponseDTO.setCreatedAt(review.getCreatedAt());
        reviewResponseDTO.setId(review.getId());
        reviewResponseDTO.setUserId(user.getId());
        reviewResponseDTO.setUserName(user.getFullName());
        return reviewResponseDTO;
    }
    public List<ReviewResponseDTO> getReviewsByProductId(int productId){
        Product product=productRepository.findById(productId).orElseThrow(()->new NoSuchElementException("Không tìm thấy sản phẩm"));
        List<Review> reviewList=reviewRepository.findAllByProductIdOrderByCreatedAtDesc(product.getId());
        List<ReviewResponseDTO> reviewResponseDTOList=new ArrayList<>();
        for (Review review:reviewList){
            if(review.getUser().isActive()==true){
                ReviewResponseDTO reviewResponseDTO=new ReviewResponseDTO();
                reviewResponseDTO.setComment(review.getComment());
                reviewResponseDTO.setRating(review.getRating());
                reviewResponseDTO.setCreatedAt(review.getCreatedAt());
                reviewResponseDTO.setId(review.getId());
                reviewResponseDTO.setUserId(review.getUser().getId());
                reviewResponseDTO.setUserName(review.getUser().getFullName());
                reviewResponseDTOList.add(reviewResponseDTO);
            }
        }
        return reviewResponseDTOList;
    }
    public ReviewResponseDTO update(int userId,int reviewId, CreateReviewRequestDTO request){
        User user = userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy người dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Review review=reviewRepository.findById(reviewId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đánh giá"));
        if (review.getUser().getId()!=user.getId()){
            throw new IllegalArgumentException("Bạn không có quyền sửa đánh giá của người khác");
        }
        if (request.getRating()==null){
            throw new IllegalArgumentException("Vui lòng chấm sao đánh giá");
        }
        if (request.getRating()<1 || request.getRating()>5){
            throw new IllegalArgumentException("Vui lòng chấm sao từ 1 đến 5 sao");
        }
        if(request.getComment()==null||request.getComment().isEmpty()){
            throw new IllegalArgumentException("Vui lòng nhập cảm nghĩ của bạn");
        }
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review=reviewRepository.save(review);
        ReviewResponseDTO reviewResponseDTO = new ReviewResponseDTO();
        reviewResponseDTO.setComment(review.getComment());
        reviewResponseDTO.setRating(review.getRating());
        reviewResponseDTO.setCreatedAt(review.getCreatedAt());
        reviewResponseDTO.setId(review.getId());
        reviewResponseDTO.setUserId(user.getId());
        reviewResponseDTO.setUserName(user.getFullName());
        return reviewResponseDTO;
    }
    public void delete(int userId,int reviewId){
        User user = userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy người dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Review review=reviewRepository.findById(reviewId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đánh giá"));
        if (review.getUser().getId()!=user.getId()&&user.getRole()!= UserRole.ADMIN){
            throw new IllegalArgumentException("Bạn không có quyền xóa đánh giá của người khác");
        }
        reviewRepository.delete(review);
    }
}
