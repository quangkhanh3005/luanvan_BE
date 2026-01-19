package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.OrderDetailResponseDTO;
import com.example.luanvan.entity.OrderDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderDetailMapper {
    @Mapping(target = "sizeName",ignore = true)
    @Mapping(target = "image",ignore = true)
    @Mapping(target = "productId",ignore = true)
    @Mapping(target = "productName",ignore = true)
    OrderDetailResponseDTO toOrderDetailResponseDTO(OrderDetail orderDetail);
    List<OrderDetailResponseDTO> toOrderDetailResponseDTOs(List<OrderDetail> orderDetails);
}
