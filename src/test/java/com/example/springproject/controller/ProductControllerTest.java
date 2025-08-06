package com.example.springproject.controller;

import com.example.springproject.dto.ProductRequestDTO;
import com.example.springproject.dto.ProductResponseDTO;
import com.example.springproject.dto.ProductStatsDTO;
import com.example.springproject.dto.UserResponseDTO;
import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.Role;
import com.example.springproject.exceptions.BusinessException;
import com.example.springproject.exceptions.DataNotFoundException;
import com.example.springproject.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController Tests - DTO Implementation")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserResponseDTO testUserResponseDTO;
    private ProductResponseDTO testProductResponseDTO;
    private ProductRequestDTO testProductRequestDTO;

    @BeforeEach
    void setUp() {
        testUserResponseDTO = new UserResponseDTO();
        testUserResponseDTO.setId(1L);
        testUserResponseDTO.setUsername("testuser");
        testUserResponseDTO.setEmail("test@example.com");
        testUserResponseDTO.setRole(Role.ADMIN);
        testUserResponseDTO.setEnabled(true);

        testProductResponseDTO = new ProductResponseDTO();
        testProductResponseDTO.setId(1L);
        testProductResponseDTO.setNome("Produto Teste");
        testProductResponseDTO.setDescricao("Descrição do produto teste");
        testProductResponseDTO.setTipo("Categoria Teste");
        testProductResponseDTO.setResponsavel(testUserResponseDTO);
        testProductResponseDTO.setStatus(DataStatus.ATIVO);
        testProductResponseDTO.setDataCriacao(LocalDateTime.now());
        testProductResponseDTO.setDataModificacao(LocalDateTime.now());

        testProductRequestDTO = new ProductRequestDTO();
        testProductRequestDTO.setNome("Produto Teste");
        testProductRequestDTO.setDescricao("Descrição do produto teste");
        testProductRequestDTO.setTipo("Categoria Teste");
        testProductRequestDTO.setResponsavelId(1L);
        testProductRequestDTO.setStatus(DataStatus.ATIVO);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("Deve criar produto com sucesso - ADMIN")
    void shouldCreateProductSuccessfully() throws Exception {
        // Given
        when(productService.createProduct(any(ProductRequestDTO.class)))
            .thenReturn(testProductResponseDTO);

        // When & Then
        mockMvc.perform(post("/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Produto Teste"))
                .andExpect(jsonPath("$.descricao").value("Descrição do produto teste"))
                .andExpect(jsonPath("$.tipo").value("Categoria Teste"))
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.responsavel.username").value("testuser"));

        verify(productService).createProduct(any(ProductRequestDTO.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("Deve retornar erro 400 ao criar produto com dados inválidos")
    void shouldReturn400WhenCreatingProductWithInvalidData() throws Exception {
        // Given
        when(productService.createProduct(any(ProductRequestDTO.class)))
            .thenThrow(new BusinessException("Nome é obrigatório"));

        // When & Then
        mockMvc.perform(post("/products")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductRequestDTO)))
                .andExpect(status().isBadRequest());

        verify(productService).createProduct(any(ProductRequestDTO.class));
    }

    @Test
    @WithMockUser(authorities = "READ")
    @DisplayName("Deve buscar produto por ID com sucesso - READ")
    void shouldFindProductByIdSuccessfully() throws Exception {
        // Given
        when(productService.findById(1L)).thenReturn(testProductResponseDTO);

        // When & Then
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Produto Teste"))
                .andExpect(jsonPath("$.responsavel.username").value("testuser"));

        verify(productService).findById(1L);
    }

    @Test
    @WithMockUser(authorities = "READ")
    @DisplayName("Deve retornar 404 ao buscar produto inexistente")
    void shouldReturn404WhenProductNotFound() throws Exception {
        // Given
        when(productService.findById(1L)).thenThrow(new DataNotFoundException("Produto não encontrado"));

        // When & Then
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isNotFound());

        verify(productService).findById(1L);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("Deve atualizar produto com sucesso - ADMIN")
    void shouldUpdateProductSuccessfully() throws Exception {
        // Given
        ProductResponseDTO updatedProduct = new ProductResponseDTO();
        updatedProduct.setId(1L);
        updatedProduct.setNome("Produto Atualizado");
        updatedProduct.setResponsavel(testUserResponseDTO);
        
        when(productService.updateProduct(eq(1L), any(ProductRequestDTO.class)))
            .thenReturn(updatedProduct);

        // When & Then
        mockMvc.perform(put("/products/1")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(testProductRequestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Produto Atualizado"));

        verify(productService).updateProduct(eq(1L), any(ProductRequestDTO.class));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("Deve desativar produto com sucesso - ADMIN")
    void shouldDeleteProductSuccessfully() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/products/1")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Produto desativado com sucesso"));

        verify(productService).deleteProduct(1L);
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("Deve ativar produto com sucesso - ADMIN")
    void shouldActivateProductSuccessfully() throws Exception {
        // Given
        when(productService.activateProduct(1L)).thenReturn(testProductResponseDTO);

        // When & Then
        mockMvc.perform(patch("/products/1/activate")
                .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.nome").value("Produto Teste"));

        verify(productService).activateProduct(1L);
    }

    @Test
    @WithMockUser(authorities = "READ")
    @DisplayName("Deve buscar estatísticas de produtos com sucesso - READ")
    void shouldGetProductStatsSuccessfully() throws Exception {
        // Given
        ProductStatsDTO stats = new ProductStatsDTO(10, 8, 2, 3, 1);
        when(productService.getProductStats()).thenReturn(stats);

        // When & Then
        mockMvc.perform(get("/products/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(10L))
                .andExpect(jsonPath("$.activeProducts").value(8L))
                .andExpect(jsonPath("$.inactiveProducts").value(2L))
                .andExpect(jsonPath("$.totalTipos").value(3L))
                .andExpect(jsonPath("$.qtdLastUpdateToday").value(1L));

        verify(productService).getProductStats();
    }
}

