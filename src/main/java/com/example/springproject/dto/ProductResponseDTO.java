package com.example.springproject.dto;

import com.example.springproject.enums.DataStatus;
import com.example.springproject.model.Product;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {
    
    private Long id;
    private String nome;
    private String descricao;
    private String tipo;
    private UserResponseDTO responsavel;
    private LocalDateTime dataCriacao;
    private LocalDateTime dataModificacao;
    private DataStatus status;
}

