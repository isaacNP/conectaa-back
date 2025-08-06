package com.example.springproject.repository;

import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.ProductType;
import com.example.springproject.model.Product;
import com.example.springproject.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Integer countByStatus(DataStatus status);

    @Query("SELECT p FROM Product p WHERE " +
           "((LOWER(p.nome) LIKE CONCAT(CONCAT('%', LOWER(:nome)), '%')) OR :nome IS NULL ) AND " +
           "((LOWER(p.tipo) LIKE CONCAT(CONCAT('%', LOWER(:tipo)), '%')) OR :tipo IS NULL ) AND " +
           "(:status IS NULL OR p.status = :status)")
    Page<Product> findWithFilters(@Param("nome") String nome,
                                  @Param("tipo") String tipo,
                                  @Param("status") DataStatus status,
                                  Pageable pageable);

    @Query("SELECT DISTINCT p.tipo FROM Product p ORDER BY p.tipo")
    List<String> findDistinctTipos();

    boolean existsByNome(String nome);

    Page<Product> findByResponsavelId(Long responsavelId, Pageable pageable);

    @Query("SELECT p FROM Product p where (:status IS NULL OR p.status = :status) ORDER BY p.dataModificacao DESC")
    List<Product> buscarProdutosPorStatusAndLimit(@Param("status") DataStatus status, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.dataModificacao >= :dateStart AND p.dataModificacao < :dateEnd ")
    Long getQtdToUpdateToday(@Param("dateStart") LocalDateTime dateStart, @Param("dateEnd") LocalDateTime dateEnd);
}

