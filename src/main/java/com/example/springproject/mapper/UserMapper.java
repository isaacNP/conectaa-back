package com.example.springproject.mapper;

import com.example.springproject.dto.RegisterRequestDTO;
import com.example.springproject.dto.UserRequestDTO;
import com.example.springproject.dto.UserResponseDTO;
import com.example.springproject.enums.Role;
import com.example.springproject.model.User;

public class UserMapper {

    public static UserResponseDTO toDTO(User user) {
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(user.getId());
        userResponseDTO.setUsername(user.getUsername());
        userResponseDTO.setEmail(user.getEmail());
        userResponseDTO.setRole(user.getRole());
        userResponseDTO.setEnabled(user.getEnabled());

        return userResponseDTO;
    }

    public static User toEntity(UserRequestDTO userRequestDTO) {
        User user = new User();
        user.setUsername(userRequestDTO.getUsername());
        user.setEmail(userRequestDTO.getEmail());
        user.setRole(userRequestDTO.getRole());
        user.setEnabled(userRequestDTO.getEnabled());
        return user;
    }

    public static UserRequestDTO registerToDTO(RegisterRequestDTO registerRequest) {

        UserRequestDTO userRequestDTO = new UserRequestDTO();
        userRequestDTO.setUsername(registerRequest.getUsername());
        userRequestDTO.setPassword(registerRequest.getPassword());
        userRequestDTO.setEmail(registerRequest.getEmail());
        userRequestDTO.setRole(Role.READ);
        userRequestDTO.setEnabled(true);
        return userRequestDTO;
    }
}
