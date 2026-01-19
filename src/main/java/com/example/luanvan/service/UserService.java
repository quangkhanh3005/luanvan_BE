package com.example.luanvan.service;

import com.example.luanvan.dto.request.ChangePasswordRequest;
import com.example.luanvan.dto.request.LoginRequestDTO;
import com.example.luanvan.dto.request.RegisterRequestDTO;
import com.example.luanvan.dto.request.UpdateUserRequestDTO;
import com.example.luanvan.dto.response.AdminUsersResponseDTO;
import com.example.luanvan.dto.response.LoginResponseDTO;
import com.example.luanvan.dto.response.UserResponseDTO;
import com.example.luanvan.entity.User;
import com.example.luanvan.enums.UserRole;
import com.example.luanvan.mapper.UserMapper;
import com.example.luanvan.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;


@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JWTService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, UserMapper userMapper, JWTService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
    }

    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        User user = userRepository.findByEmail(loginRequestDTO.getEmail());
        if (user == null||!passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Tài khoản hoặc mật khẩu không đúng");
        }
        if (!user.isActive()){
            throw new IllegalArgumentException("Tài khoản này đã bị khóa");
        }
        String token = jwtService.createToken(user);
        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setToken(token);
        loginResponseDTO.setFullName(user.getFullName());
        loginResponseDTO.setRole(user.getRole().name());
        loginResponseDTO.setUserId(user.getId());
        return loginResponseDTO;
    }
    public void Register(RegisterRequestDTO registerRequestDTO) {
        if (registerRequestDTO.getEmail() == null ||registerRequestDTO.getPassword() == null||registerRequestDTO.getConfirmPassword() == null) {
            throw new IllegalArgumentException("Thông tin phải nhập đầy đủ");
        }
        String email = registerRequestDTO.getEmail().trim();
        String password = registerRequestDTO.getPassword().trim();
        String confirmPassword = registerRequestDTO.getConfirmPassword().trim();
        String emailRegex="^[a-zA-Z0-9._%+-]{2,}@[a-zA-Z0-9]{2,}\\.[a-zA-Z]{2,}$";
        if (!email.matches(emailRegex)) {
            throw new IllegalArgumentException("Email không hợp lệ");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email này đã được đăng ký");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu và xác nhận mật khẩu không trùng khớp");
        }
        User user = new User();
        user.setEmail(email);
        user.setActive(true);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public UserResponseDTO getUser(int id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Không tìm thấy Người Dùng"));
        return userMapper.userToUserResponseDTO(user);
    }
    
    public UserResponseDTO updateUser(UpdateUserRequestDTO request, int id){
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        if (request.getFullName() == null || request.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Họ tên không được để trống");
        }
        if (request.getPhone() == null || request.getPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("Số điện thoại không được để trống");
        }
        if (request.getAddress() == null || request.getAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("Địa chỉ không được để trống");
        }
        if(request.getProvince()==null){
            throw new IllegalArgumentException("Vui lòng chọn tỉnh/thành phố");
        }
        if(request.getDistrict()==null){
            throw new IllegalArgumentException("Vui lòng chọn quận/huyện");
        }
        if(request.getWard()==null){
            throw new IllegalArgumentException("Vui lòng chọn phường/xã");
        }
        String emailRegex="^[a-zA-Z0-9._%+-]{2,}@[a-zA-Z0-9]{2,}\\.[a-zA-Z]{2,}$";
        if(request.getEmail().matches(emailRegex)){
            throw new IllegalArgumentException("Vui lòng nhập email đúng định dạng");
        }
        String newPhone = request.getPhone().trim();
        String newFullName = request.getFullName().trim();
        String newAddress = request.getAddress().trim();
        if(newFullName.length()<2){
            throw new IllegalArgumentException("Họ và tên không được dưới 2 ký tự");
        }
        if(newAddress.length()<5){
            throw new IllegalArgumentException("Địa chỉ không được dưới 5 ký tự");
        }
        if (!newPhone.matches("^0[0-9]{9}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ");
        }

        user.setFullName(newFullName);
        user.setPhone(newPhone);
        user.setAddress(newAddress);
        user.setDistrict(request.getDistrict());
        user.setWard(request.getWard());
        user.setProvince(request.getProvince());
        User updatedUser = userRepository.save(user);
        return userMapper.userToUserResponseDTO(updatedUser);
    }
    public void changePassword(int id, ChangePasswordRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        if (request.getNewPassword() == null) {
            throw new IllegalArgumentException("Mật khẩu mới không được để trống");
        }
        if (request.getOldPassword() == null) {
            throw new IllegalArgumentException("Mật khẩu cũ không được để trống");
        }
        if (request.getConfirmPassword() == null) {
            throw new IllegalArgumentException("Xác nhận mật khẩu không được để trống");
        }
        if(!passwordEncoder.matches(request.getNewPassword(), user.getPassword())){
            throw new IllegalArgumentException("Mật khẩu cũ không chính xác");
        }
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu và xác nhận mẩu khẩu không trùng khớp");
        }
        String encodedNewPassword = passwordEncoder.encode(request.getNewPassword());
        user.setPassword(encodedNewPassword);
        userRepository.save(user);
    }


    public List<AdminUsersResponseDTO> getUsersForAdmin(){
        List<User> users= userRepository.findAllByRole(UserRole.USER);
        return userMapper.userToAdminUsersResponseDTO(users);
    }
    public AdminUsersResponseDTO lockAccount(Integer userId){
        User user=userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng"));
        user.setActive(false);
        userRepository.save(user);
        return userMapper.userToAdminUserResponseDTO(user);
    }
    public AdminUsersResponseDTO unLockAccount(Integer userId){
        User user=userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("Không tìm thấy người dùng"));
        user.setActive(true);
        userRepository.save(user);
        return userMapper.userToAdminUserResponseDTO(user);
    }
}