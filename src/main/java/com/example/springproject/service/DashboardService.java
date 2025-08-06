package com.example.springproject.service;

import com.example.springproject.dto.*;
import com.example.springproject.enums.DataStatus;
import com.example.springproject.exceptions.DataNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    public DashboardDataDTO getDashData(String username, Boolean filterOnlyActiveProducts) throws DataNotFoundException {

        // Estatísticas de usuários
        UserStatsDTO userStats = userService.getUserStats();

        // Estatísticas de produtos
        ProductStatsDTO productStats = productService.getProductStats();

        // Produtos recentes
        DataStatus dataStatus = null;
        if(filterOnlyActiveProducts) {
            dataStatus = DataStatus.ATIVO;
        }
        List<ProductResponseDTO> recentProducts = productService.findRecentlyModified(5, dataStatus);

        // Informações do usuário atual
        UserResponseDTO currentUser = userService.findByUsername(username);

        // Tipos de produtos
        List<String> productTypes = productService.findDistinctTipos();

        return new DashboardDataDTO(userStats, productStats, recentProducts, currentUser, productTypes, LocalDateTime.now());
    }
}
