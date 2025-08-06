package com.example.springproject.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ProductStatsDTO {

    public Integer totalProducts;
    public Integer activeProducts;
    public Integer inactiveProducts;
    public Integer totalTipos;
    public Integer qtdLastUpdateToday;
}
