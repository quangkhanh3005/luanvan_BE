package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.SizeResponseDTO;
import com.example.luanvan.entity.Size;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SizeMapper {
    SizeResponseDTO toSizeResponseDTO(Size size);
    List<SizeResponseDTO> toSizeResponseDTO(List<Size> size);
}
