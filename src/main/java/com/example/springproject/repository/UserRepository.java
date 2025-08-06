package com.example.springproject.repository;

import com.example.springproject.enums.Role;
import com.example.springproject.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByRole(Role role);

    List<User> findByEnabledTrue();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    Integer countByRole(@Param("role") Role role);

    Integer countByEnabledTrue();

    @Query("SELECT u FROM User u WHERE " +
            "((LOWER(u.username) LIKE CONCAT(CONCAT('%', LOWER(:nome)), '%')) OR :nome IS NULL ) AND " +
            "(:role IS NULL or u.role = :role) AND " +
            "(:status IS NULL OR u.enabled = :status)")
    Page<User> findWithFilters(@Param("nome") String nome, @Param("role") Role role, @Param("status") Boolean status, Pageable pageable);
}

