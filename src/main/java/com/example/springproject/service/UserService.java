package com.example.springproject.service;

import com.example.springproject.dto.UserRequestDTO;
import com.example.springproject.dto.UserResponseDTO;
import com.example.springproject.dto.UserStatsDTO;
import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.Role;
import com.example.springproject.exceptions.BusinessException;
import com.example.springproject.exceptions.DataNotFoundException;
import com.example.springproject.mapper.UserMapper;
import com.example.springproject.model.User;
import com.example.springproject.repository.UserRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.example.springproject.mapper.UserMapper.toEntity;

@Service
public class UserService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + username));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(user.getRole().name())))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.getEnabled())
                .build();
    }

    @Transactional
    public UserResponseDTO createUser(UserRequestDTO userRequestDTO) throws BusinessException {

        validateNewUser(userRequestDTO);

        User newUser = UserMapper.toEntity(userRequestDTO);
        newUser.setPassword(passwordEncoder.encode(userRequestDTO.getPassword()));

        userRepository.save(newUser);
        return UserMapper.toDTO(newUser);
    }

    @Transactional
    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequestDTO) throws DataNotFoundException, BusinessException {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Usuário não encontrado"));

        Optional<User> userByEmail = userRepository.findByEmail(userRequestDTO.getEmail());

        if (!user.getEmail().equals(userRequestDTO.getEmail())
                && userByEmail.isPresent()
                && !userByEmail.get().getId().equals(id)) {

            throw new BusinessException("Email já existe");
        }

        user.setEmail(userRequestDTO.getEmail());
        user.setRole(userRequestDTO.getRole());
        user.setEnabled(userRequestDTO.getEnabled());

        User savedUser = userRepository.save(user);
        return UserMapper.toDTO(savedUser);
    }

    @Transactional
    public void deleteUser(Long id) throws DataNotFoundException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Usuário não encontrado"));

        user.setEnabled(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private void validateNewUser(UserRequestDTO userRequestDTO) throws BusinessException {
        if (userRepository.existsByUsername(userRequestDTO.getUsername())) {
            throw new BusinessException("Username já existe");
        }

        if (userRepository.existsByEmail(userRequestDTO.getEmail())) {
            throw new BusinessException("Email já existe");
        }
    }

    public UserResponseDTO findById(Long id) throws DataNotFoundException {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Usuário não encontrado"));

        return UserMapper.toDTO(user);
    }

    public UserResponseDTO findByUsername(String username) throws DataNotFoundException {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new DataNotFoundException("Usuário não encontrado"));

        return UserMapper.toDTO(user);
    }

    public Page<UserResponseDTO> findWithFilters(String nome, Role role, DataStatus status, Pageable pageable) {

        Boolean filterStatus = null;
        if(status != null) {
            filterStatus = DataStatus.ATIVO.equals(status);
        }

        return userRepository.findWithFilters(nome, role, filterStatus, pageable)
                .map(UserMapper::toDTO);
    }

    public List<UserResponseDTO> findByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<UserResponseDTO> findActiveUsers() {
        return userRepository.findByEnabledTrue().stream()
                .map(UserMapper::toDTO)
                .collect(Collectors.toList());
    }

    public UserStatsDTO getUserStats() {
        Integer totalUsers = (int) userRepository.count();
        Integer activeUsers = userRepository.countByEnabledTrue();
        Integer adminUsers = userRepository.countByRole(Role.ADMIN);
        Integer readUsers = userRepository.countByRole(Role.READ);

        return new UserStatsDTO(totalUsers, activeUsers, adminUsers, readUsers);
    }
}

