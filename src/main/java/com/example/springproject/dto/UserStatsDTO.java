package com.example.springproject.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserStatsDTO {
    public Integer totalUsers;
    public Integer activeUsers;
    public Integer adminUsers;
    public Integer readUsers;
}
