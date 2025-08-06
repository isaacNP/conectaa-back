package com.example.springproject.mapper;

import com.example.springproject.dto.ProductResponseDTO;
import com.example.springproject.dto.UserResponseDTO;
import com.example.springproject.model.Product;

public class ProductMapper {

    public static ProductResponseDTO toDTO(Product product) {
        UserResponseDTO userDTO = UserMapper.toDTO(product.getResponsavel());

        ProductResponseDTO productResponseDTO = new ProductResponseDTO();
        productResponseDTO.setId(product.getId());
        productResponseDTO.setNome(product.getNome());
        productResponseDTO.setDescricao(product.getDescricao());
        productResponseDTO.setTipo(product.getTipo());
        productResponseDTO.setStatus(product.getStatus());
        productResponseDTO.setDataCriacao(product.getDataCriacao());
        productResponseDTO.setDataModificacao(product.getDataModificacao());
        productResponseDTO.setResponsavel(userDTO);
        return productResponseDTO;
    }
}
