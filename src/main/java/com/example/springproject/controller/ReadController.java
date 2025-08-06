package com.example.springproject.controller;

import com.example.springproject.dto.*;
import com.example.springproject.exceptions.DataNotFoundException;
import com.example.springproject.service.DashboardService;
import com.example.springproject.service.UserService;
import com.example.springproject.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/read")
@CrossOrigin(origins = "*")
@PreAuthorize("hasAnyAuthority('ADMIN', 'READ')")
@Tag(name = "Leitura", description = "Endpoints de leitura - Requer role ADMIN ou READ")
@SecurityRequirement(name = "Bearer Authentication")
public class ReadController {

    @Autowired
    private UserService userService;

    @Autowired
    private ProductService productService;

    @Autowired
    private DashboardService dashBoardService;

    @GetMapping("/profile")
    @Operation(summary = "Perfil do usuário atual", description = "Retorna o perfil do usuário logado")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Perfil retornado com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado"),
        @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UserResponseDTO> getCurrentUserProfile() throws DataNotFoundException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        UserResponseDTO user = userService.findByUsername(username);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/users/active")
    @Operation(summary = "Usuários ativos", description = "Lista todos os usuários ativos do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Lista de usuários ativos retornada com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<List<UserResponseDTO>> getActiveUsers() {
        List<UserResponseDTO> activeUsers = userService.findActiveUsers();
        return ResponseEntity.ok(activeUsers);
    }

    @GetMapping("/users/count")
    @Operation(summary = "Contadores de usuários", description = "Retorna contadores de usuários do sistema")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Contadores retornados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<UserStatsDTO> getUserCount() {
        UserStatsDTO stats = userService.getUserStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/products/stats")
    @Operation(summary = "Estatísticas de produtos", description = "Retorna estatísticas gerais dos produtos")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Estatísticas retornadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<ProductStatsDTO> getProductStats() {
        ProductStatsDTO stats = productService.getProductStats();
        return ResponseEntity.ok(stats);
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Dados do dashboard", description = "Retorna dados consolidados para o dashboard")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Dados do dashboard retornados com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<DashboardDataDTO> getDashboardData() throws DataNotFoundException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ADMIN"));

        DashboardDataDTO dashboardData = dashBoardService.getDashData(authentication.getName(), !isAdmin);
        return ResponseEntity.ok(dashboardData);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Verifica o status do serviço")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Serviço funcionando corretamente"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("message", "Serviço funcionando corretamente");
        health.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(health);
    }

    @GetMapping("/info")
    @Operation(summary = "Informações da aplicação", description = "Retorna informações gerais da aplicação")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Informações retornadas com sucesso"),
        @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<Map<String, Object>> getApplicationInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        Map<String, Object> info = new HashMap<>();
        info.put("applicationName", "Spring Project");
        info.put("version", "1.0.0");
        info.put("currentUser", authentication.getName());
        info.put("authorities", authentication.getAuthorities());
        info.put("timestamp", java.time.LocalDateTime.now());
        info.put("features", List.of("JWT Authentication", "Role-based Access", "CRUD Operations", "Swagger Documentation"));
        
        return ResponseEntity.ok(info);
    }
}

