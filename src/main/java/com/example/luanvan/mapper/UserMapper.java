package com.example.luanvan.mapper;

import com.example.luanvan.dto.response.AdminUsersResponseDTO;
import com.example.luanvan.dto.response.UserResponseDTO;
import com.example.luanvan.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target = "fullName", ignore = false)
    @Mapping(target = "province", ignore = false)
    @Mapping(target = "district", ignore = false)
    @Mapping(target = "ward", ignore = false)
    UserResponseDTO userToUserResponseDTO(User user);
    AdminUsersResponseDTO userToAdminUserResponseDTO(User user);
    List<AdminUsersResponseDTO> userToAdminUsersResponseDTO(List<User> users);
}
