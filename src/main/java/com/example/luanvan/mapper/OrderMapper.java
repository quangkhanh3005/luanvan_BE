package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.AdminOrderResponseDTO;
import com.example.luanvan.dto.response.OrderResponseDTO;
import com.example.luanvan.entity.Order;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring",uses = {OrderDetailMapper.class})
public interface OrderMapper {
    @Mapping(target = "orderDetails",ignore = true)
    @Mapping(target = "createdAt",ignore = false)
    @Mapping(target = "shippingPrice", ignore = false)
    @Mapping(target = "updatedAt", ignore = false)
    OrderResponseDTO toOrderResponseDTO(Order order);
    List<OrderResponseDTO> toOrderResponseDTOs(List<Order> orders);
    @Mapping(target = "createdAt",ignore = false)
    AdminOrderResponseDTO toAdminOrderResponseDTO(Order order);
    List<AdminOrderResponseDTO> toAdminOrderResponseDTOs(List<Order> orders);
}
