package com.example.springproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardDataDTO {

    private UserStatsDTO userStatsDTO;
    private ProductStatsDTO productStats;
    private List<ProductResponseDTO> recentProducts;
    private UserResponseDTO currentUser;
    private List<String> productTypes;
    private LocalDateTime timestamp;
}
