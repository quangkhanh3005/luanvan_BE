package com.example.luanvan.service;

import com.example.luanvan.dto.request.CheckOutRequestDTO;
import com.example.luanvan.dto.request.OrderCheckoutResponseDTO;
import com.example.luanvan.dto.response.*;
import com.example.luanvan.entity.*;
import com.example.luanvan.enums.OrderStatus;
import com.example.luanvan.enums.UserRole;
import com.example.luanvan.mapper.OrderDetailMapper;
import com.example.luanvan.mapper.OrderMapper;
import com.example.luanvan.mapper.VoucherMapper;
import com.example.luanvan.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository productVariantRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;
    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;

    public OrderService(OrderRepository orderRepository, UserRepository userRepository, CartRepository cartRepository, ProductVariantRepository productVariantRepository, OrderDetailRepository orderDetailRepository, CartItemRepository cartItemRepository, OrderMapper orderMapper, OrderDetailMapper orderDetailMapper, VoucherRepository voucherRepository, VoucherMapper voucherMapper) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.productVariantRepository = productVariantRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderMapper = orderMapper;
        this.orderDetailMapper = orderDetailMapper;
        this.voucherRepository = voucherRepository;
        this.voucherMapper = voucherMapper;
    }
    public CheckOutResponseDTO getCheckOut(int userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        CheckOutResponseDTO checkOutResponseDTO =new CheckOutResponseDTO();
        checkOutResponseDTO.setAddress(user.getAddress());
        checkOutResponseDTO.setFullName(user.getFullName());
        checkOutResponseDTO.setPhone(user.getPhone());
        checkOutResponseDTO.setProvince(user.getProvince());
        checkOutResponseDTO.setWard(user.getWard());
        checkOutResponseDTO.setDistrict(user.getDistrict());
        return checkOutResponseDTO;
    }
    @Transactional
    public OrderCheckoutResponseDTO createOrderByVNPay(CheckOutRequestDTO request, int userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Cart cart=cartRepository.findByUserId(user.getId());
        if(cart==null||cart.getCartItems().isEmpty()){
            throw new IllegalArgumentException("Giỏ hàng trống, không thể đặt hàng!");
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
        if(request.getDistrict().getDistrictId()==null||request.getWard().getWardCode()==null||request.getProvince().getProvinceID()==null){
            throw new IllegalArgumentException("Vui lòng chọn các thông tin giao hàng");
        }
        String phone = request.getPhone().trim();
        String fullName = request.getFullName().trim();
        String addressUser = request.getAddress().trim();
        if(fullName.length()<2){
            throw new IllegalArgumentException("Họ và tên không được dưới 2 ký tự");
        }
        if(addressUser.length()<5){
            throw new IllegalArgumentException("Địa chỉ không được dưới 5 ký tự");
        }
        if (!phone.matches("^0[0-9]{9}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ");
        }

        boolean isUpdated = false;
        if (user.getFullName() == null) {
            user.setFullName(fullName);
            isUpdated = true;
        }
        if (user.getPhone() == null) {
            user.setPhone(phone);
            isUpdated = true;
        }
        if (user.getAddress() == null) {
            user.setAddress(addressUser);
            isUpdated = true;
        }
        if(user.getProvince()==null){
            user.setProvince(request.getProvince().getProvinceID());
            isUpdated = true;
        }
        if(user.getDistrict()==null){
            user.setDistrict(request.getDistrict().getDistrictId());
            isUpdated = true;
        }
        if(user.getWard()==null){
            user.setWard(request.getWard().getWardCode());
            isUpdated = true;
        }
        if (isUpdated) {
            userRepository.save(user);
        }
        String addressOrder=addressUser+", "+request.getWard().getWardName()+", "+request.getDistrict().getDistrictName()+", "+request.getProvince().getProvinceName();
        Order order=new Order();
        order.setUser(user);
        order.setAddress(addressOrder);
        order.setPhone(phone);
        order.setRecipientName(fullName);
        order.setNote(request.getNote());
        order.setOrderStatus(OrderStatus.WAITING_PAYMENT);
        order.setPaymentMethod("VNPAY");
        order.setShippingPrice(request.getShippingPrice());
        LocalDateTime createdAt=LocalDateTime.now();
        order.setCreatedAt(createdAt);
        order.setUpdatedAt(createdAt);
        order = orderRepository.save(order);
        int totalPriceOrder=0;
        List<OrderDetail> orderDetails=new ArrayList<>();
        for (CartItem cartItem : cart.getCartItems()) {
            ProductVariant productVariant = cartItem.getProductVariant();
            if(!productVariant.getProduct().isActive()){
                throw new IllegalArgumentException(("Sản phẩm đã ngừng kinh doanh"));
            }
            if(productVariant.getQuantity()<cartItem.getQuantity()){
                throw new IllegalArgumentException(("Sản phẩm không đủ số lượng"));
            }
            productVariant.setQuantity(productVariant.getQuantity()-cartItem.getQuantity());
            productVariantRepository.save(productVariant);
            OrderDetail orderDetail=new OrderDetail();
            orderDetail.setOrder(order);
            orderDetail.setVariant(productVariant);
            int price=productVariant.getProduct().getPrice();
            int quantity=cartItem.getQuantity();
            int totalPrice=price*quantity;
            orderDetail.setPrice(price);
            orderDetail.setQuantity(quantity);
            orderDetails.add(orderDetail);
            totalPriceOrder+=totalPrice;
        }
        int discountPrice=0;
        if(request.getCodeVoucher()!=null&&!request.getCodeVoucher().trim().isEmpty()){
            Voucher voucher=voucherRepository.findVoucherByCode(request.getCodeVoucher()).orElseThrow(()-> new NoSuchElementException("Không tìm thấy mã giảm giá"));
            LocalDate dateNow = LocalDate.now();
            if (voucher.getStartDate().isAfter(dateNow)) {
                throw new IllegalArgumentException("Mã giảm giá chưa đến thời gian sử dụng");
            }
            if (voucher.getEndDate().isBefore(dateNow)) {
                throw new IllegalArgumentException("Mã giảm giá đã hết hạn");
            }
            discountPrice=voucher.getValue();
            order.setVoucher(voucher);
        }
        if(totalPriceOrder-discountPrice>0){
            totalPriceOrder=totalPriceOrder-discountPrice;
        }
        else {
            totalPriceOrder=0;
        }
        totalPriceOrder=totalPriceOrder+request.getShippingPrice();
        if(totalPriceOrder<5000){
            throw new IllegalArgumentException("Đơn hàng dưới 5.000 vui lòng chọn phương thức COD");
        }
        orderDetailRepository.saveAll(orderDetails);
        order.setTotalPrice(totalPriceOrder);
        order.setOrderDetails(orderDetails);
        order = orderRepository.save(order);
        OrderCheckoutResponseDTO orderCheckoutResponseDTO=new OrderCheckoutResponseDTO();
        orderCheckoutResponseDTO.setOrderId(order.getId());
        orderCheckoutResponseDTO.setOrderStatus(order.getOrderStatus().toString());
        orderCheckoutResponseDTO.setPaymentMethod(order.getPaymentMethod());
        orderCheckoutResponseDTO.setTotalPrice(order.getTotalPrice());
        return orderCheckoutResponseDTO;
    }

    @Transactional
    public OrderCheckoutResponseDTO createOrder(CheckOutRequestDTO request, int userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        Cart cart=cartRepository.findByUserId(user.getId());
        if(cart==null||cart.getCartItems().isEmpty()){
            throw new IllegalArgumentException("Giỏ hàng trống, không thể đặt hàng!");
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
        if(request.getDistrict().getDistrictId()==null||request.getWard().getWardCode()==null||request.getProvince().getProvinceID()==null){
            throw new IllegalArgumentException("Vui lòng chọn các thông tin giao hàng");
        }
        String phone = request.getPhone().trim();
        String fullName = request.getFullName().trim();
        String addressUser = request.getAddress().trim();
        if(fullName.length()<2){
            throw new IllegalArgumentException("Họ và tên không được dưới 2 ký tự");
        }
        if(addressUser.length()<5){
            throw new IllegalArgumentException("Địa chỉ không được dưới 5 ký tự");
        }
        if (!phone.matches("^0[0-9]{9}$")) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ");
        }

        boolean isUpdated = false;
        if (user.getFullName() == null) {
            user.setFullName(fullName);
            isUpdated = true;
        }
        if (user.getPhone() == null) {
            user.setPhone(phone);
            isUpdated = true;
        }
        if (user.getAddress() == null) {
            user.setAddress(addressUser);
            isUpdated = true;
        }
        if(user.getProvince()==null){
            user.setProvince(request.getProvince().getProvinceID());
            isUpdated = true;
        }
        if(user.getDistrict()==null){
            user.setDistrict(request.getDistrict().getDistrictId());
            isUpdated = true;
        }
        if(user.getWard()==null){
            user.setWard(request.getWard().getWardCode());
            isUpdated = true;
        }
        if (isUpdated) {
            userRepository.save(user);
        }
        String addressOrder=addressUser+", "+request.getWard().getWardName()+", "+request.getDistrict().getDistrictName()+", "+request.getProvince().getProvinceName();
        Order order=new Order();
        order.setUser(user);
        order.setAddress(addressOrder);
        order.setPhone(phone);
        order.setRecipientName(fullName);
        order.setNote(request.getNote());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentMethod("COD");
        order.setShippingPrice(request.getShippingPrice());
        LocalDateTime createdAt=LocalDateTime.now();
        order.setCreatedAt(createdAt);
        order.setUpdatedAt(createdAt);
        order = orderRepository.save(order);
        int totalPriceOrder=0;
        List<OrderDetail> orderDetails=new ArrayList<>();
        for (CartItem cartItem : cart.getCartItems()) {
            ProductVariant productVariant = cartItem.getProductVariant();
            if(!productVariant.getProduct().isActive()){
                throw new IllegalArgumentException(("Sản phẩm đã ngừng kinh doanh"));
            }
            if(productVariant.getQuantity()<cartItem.getQuantity()){
                throw new IllegalArgumentException(("Sản phẩm không đủ số lượng"));
            }
            productVariant.setQuantity(productVariant.getQuantity()-cartItem.getQuantity());
            productVariantRepository.save(productVariant);
            OrderDetail orderDetail=new OrderDetail();
            orderDetail.setOrder(order);
            orderDetail.setVariant(productVariant);
            int price=productVariant.getProduct().getPrice();
            int quantity=cartItem.getQuantity();
            int totalPrice=price*quantity;
            orderDetail.setPrice(price);
            orderDetail.setQuantity(quantity);
            orderDetails.add(orderDetail);
            totalPriceOrder+=totalPrice;
        }
        orderDetailRepository.saveAll(orderDetails);
        int discountPrice=0;
        if(request.getCodeVoucher()!=null&&!request.getCodeVoucher().trim().isEmpty()){
            Voucher voucher=voucherRepository.findVoucherByCode(request.getCodeVoucher()).orElseThrow(()-> new NoSuchElementException("Không tìm thấy mã giảm giá"));
            LocalDate dateNow = LocalDate.now();
            if (voucher.getStartDate().isAfter(dateNow)) {
                throw new IllegalArgumentException("Mã giảm giá chưa đến thời gian sử dụng");
            }
            if (voucher.getEndDate().isBefore(dateNow)) {
                throw new IllegalArgumentException("Mã giảm giá đã hết hạn");
            }
            discountPrice=voucher.getValue();
            order.setVoucher(voucher);
        }
        if(totalPriceOrder-discountPrice>0){
            totalPriceOrder=totalPriceOrder-discountPrice;
        }
        else {
            totalPriceOrder=0;
        }
        totalPriceOrder=totalPriceOrder+request.getShippingPrice();
        order.setTotalPrice(totalPriceOrder);
        order.setOrderDetails(orderDetails);
        order = orderRepository.save(order);
        cartItemRepository.deleteAll(cart.getCartItems());
        OrderCheckoutResponseDTO orderCheckoutResponseDTO=new OrderCheckoutResponseDTO();
        orderCheckoutResponseDTO.setOrderId(order.getId());
        orderCheckoutResponseDTO.setOrderStatus(order.getOrderStatus().toString());
        orderCheckoutResponseDTO.setPaymentMethod(order.getPaymentMethod());
        orderCheckoutResponseDTO.setTotalPrice(order.getTotalPrice());
        return orderCheckoutResponseDTO;
    }
    public List<OrderResponseDTO> getAllOrdersByUser(int userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        List<Order> orders=orderRepository.findAllByUserIdOrderByCreatedAtDesc(user.getId());
        List<OrderResponseDTO> orderResponseDTOS=new ArrayList<>();
        for (Order order : orders) {
            List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
            List<OrderDetail> orderDetails=order.getOrderDetails();
            for (OrderDetail orderDetail : orderDetails) {
                OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
                orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
                orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
                orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
                ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
                orderDetailResponseDTO.setImage(image.getImageUrl());
                orderDetailResponseDTOS.add(orderDetailResponseDTO);
            }
            OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
            orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
            orderResponseDTOS.add(orderResponseDTO);
        }
        return orderResponseDTOS;
    }
    public OrderResponseDTO getOrderById(int orderId,int userId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy Người Dùng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        if(user.getId()!=order.getUser().getId()&&user.getRole()!=UserRole.ADMIN){
            throw new RuntimeException("Bạn không có quyền làm vậy");
        }
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        VoucherDTOResponse voucherDTOResponse=new VoucherDTOResponse();
        if(order.getVoucher()!=null){
            voucherDTOResponse= voucherMapper.voucherToVoucherDTOResponse(order.getVoucher());
        }
        orderResponseDTO.setVoucher(voucherDTOResponse);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
    @Transactional
    public void changeStatusByPayment(int orderId,boolean checkPayment){
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if(order.getOrderStatus()!=OrderStatus.WAITING_PAYMENT){
            return;
        }
        User user=order.getUser();
        if(checkPayment){
            Cart cart=cartRepository.findByUserId(user.getId());
            order.setOrderStatus(OrderStatus.PENDING);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            cartItemRepository.deleteAll(cart.getCartItems());
        }
        else{
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setUpdatedAt(LocalDateTime.now());
            orderRepository.save(order);
            List<OrderDetail> orderDetails=order.getOrderDetails();
            for(OrderDetail orderDetail:orderDetails){
                ProductVariant productVariant=orderDetail.getVariant();
                int newQuantity=productVariant.getQuantity()+orderDetail.getQuantity();
                productVariant.setQuantity(newQuantity);
                productVariantRepository.save(productVariant);
            }
        }
    }
    public List<AdminOrderResponseDTO> getOrdersForAdmin(OrderStatus status) {
        List<Order> orders=orderRepository.findAllByStatus(status);
        return orderMapper.toAdminOrderResponseDTOs(orders);
    }
    @Transactional
    public OrderResponseDTO confirmOrder(int orderId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus()!=OrderStatus.PENDING&&order.getOrderStatus()!=OrderStatus.WAITING_PAYMENT) {
            throw new IllegalArgumentException("Trạng thái đơn hàng lúc này không thể xác nhận");
        }
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        VoucherDTOResponse voucherDTOResponse=new VoucherDTOResponse();
        if(order.getVoucher()!=null){
            voucherDTOResponse= voucherMapper.voucherToVoucherDTOResponse(order.getVoucher());
        }
        orderResponseDTO.setVoucher(voucherDTOResponse);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
    @Transactional
    public OrderResponseDTO shipOrder(int orderId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus()!=OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException("Trạng thái đơn hàng lúc này không thể giao hàng");
        }
        order.setOrderStatus(OrderStatus.SHIPPING);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        VoucherDTOResponse voucherDTOResponse=new VoucherDTOResponse();
        if(order.getVoucher()!=null){
            voucherDTOResponse= voucherMapper.voucherToVoucherDTOResponse(order.getVoucher());
        }
        orderResponseDTO.setVoucher(voucherDTOResponse);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
    @Transactional
    public OrderResponseDTO cancelOrder(int orderId, int userId) {
        User user=userRepository.findById(userId).orElseThrow(()->new NoSuchElementException("Không tìm thấy người dùng"));
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if(!user.isActive()){
            throw new AccessDeniedException("Tài khoản bạn đã bị khóa");
        }
        if(user.getRole()!=UserRole.ADMIN &&user.getId()!=order.getUser().getId()){
            throw new IllegalArgumentException("Bạn không có quyền hủy đơn của người khác");
        }
        if (order.getOrderStatus()!=OrderStatus.PENDING) {
            throw new IllegalArgumentException("Trạng thái đơn hàng lúc này không thể hủy");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
    @Transactional
    public OrderResponseDTO cancelOrderAdmin(int orderId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus()==OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Trạng thái đơn hàng lúc này không thể hủy");
        }
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
    @Transactional
    public OrderResponseDTO completeOrder(int orderId) {
        Order order=orderRepository.findById(orderId).orElseThrow(()->new NoSuchElementException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus()!=OrderStatus.SHIPPING){
            throw new IllegalArgumentException("Trạng thái đơn hàng lúc này không thể hoàn thành");
        }
        order.setOrderStatus(OrderStatus.COMPLETED);
        order.setUpdatedAt(LocalDateTime.now());
        orderRepository.save(order);
        List<OrderDetailResponseDTO> orderDetailResponseDTOS=new ArrayList<>();
        List<OrderDetail> orderDetails=order.getOrderDetails();
        for (OrderDetail orderDetail : orderDetails) {
            OrderDetailResponseDTO orderDetailResponseDTO=orderDetailMapper.toOrderDetailResponseDTO(orderDetail);
            orderDetailResponseDTO.setProductName(orderDetail.getVariant().getProduct().getName());
            orderDetailResponseDTO.setSizeName(orderDetail.getVariant().getSize().getName());
            orderDetailResponseDTO.setProductId(orderDetail.getVariant().getProduct().getId());
            ProductImage image=orderDetail.getVariant().getProduct().getImages().get(0);
            orderDetailResponseDTO.setImage(image.getImageUrl());
            orderDetailResponseDTOS.add(orderDetailResponseDTO);
        }
        OrderResponseDTO orderResponseDTO=orderMapper.toOrderResponseDTO(order);
        orderResponseDTO.setOrderDetails(orderDetailResponseDTOS);
        return orderResponseDTO;
    }
}
