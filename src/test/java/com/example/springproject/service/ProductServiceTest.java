package com.example.springproject.service;

import com.example.springproject.dto.ProductRequestDTO;
import com.example.springproject.dto.ProductResponseDTO;
import com.example.springproject.dto.ProductStatsDTO;
import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.Role;
import com.example.springproject.exceptions.BusinessException;
import com.example.springproject.exceptions.DataNotFoundException;
import com.example.springproject.model.Product;
import com.example.springproject.model.User;
import com.example.springproject.repository.ProductRepository;
import com.example.springproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Tests - DTO Implementation")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductService productService;

    private User testUser;
    private Product testProduct;
    private ProductRequestDTO testProductRequestDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setRole(Role.ADMIN);
        testUser.setEnabled(true);

        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setNome("Produto Teste");
        testProduct.setDescricao("Descrição do produto teste");
        testProduct.setTipo("Categoria Teste");
        testProduct.setResponsavel(testUser);
        testProduct.setStatus(DataStatus.ATIVO);
        testProduct.setDataCriacao(LocalDateTime.now());
        testProduct.setDataModificacao(LocalDateTime.now());

        testProductRequestDTO = new ProductRequestDTO();
        testProductRequestDTO.setNome("Produto Teste");
        testProductRequestDTO.setDescricao("Descrição do produto teste");
        testProductRequestDTO.setTipo("Categoria Teste");
        testProductRequestDTO.setResponsavelId(1L);
        testProductRequestDTO.setStatus(DataStatus.ATIVO);
    }

    @Test
    @DisplayName("Deve criar produto com sucesso usando DTO")
    void shouldCreateProductSuccessfully() throws DataNotFoundException, BusinessException {
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.existsByNome("Produto Teste")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        
        ProductResponseDTO result = productService.createProduct(testProductRequestDTO);

        
        assertNotNull(result);
        assertEquals("Produto Teste", result.getNome());
        assertEquals("Descrição do produto teste", result.getDescricao());
        assertEquals("Categoria Teste", result.getTipo());
        assertEquals(DataStatus.ATIVO, result.getStatus());
        assertNotNull(result.getResponsavel());
        assertEquals("testuser", result.getResponsavel().getUsername());

        verify(userRepository).findById(1L);
        verify(productRepository).existsByNome("Produto Teste");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar produto com responsável inexistente")
    void shouldThrowExceptionWhenResponsavelNotFound() {
        
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(DataNotFoundException.class,
            () -> productService.createProduct(testProductRequestDTO));
        
        assertEquals("Responsável não encontrado", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar produto com nome duplicado")
    void shouldThrowExceptionWhenProductNameAlreadyExists() {
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.existsByNome("Produto Teste")).thenReturn(true);

        Exception exception = assertThrows(BusinessException.class,
            () -> productService.createProduct(testProductRequestDTO));
        
        assertEquals("Já existe um produto com este nome", exception.getMessage());
        verify(productRepository).existsByNome("Produto Teste");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void shouldFindProductByIdSuccessfully() throws DataNotFoundException {
        
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        
        ProductResponseDTO result = productService.findById(1L);

        
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Produto Teste", result.getNome());
        assertEquals("testuser", result.getResponsavel().getUsername());

        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar produto inexistente")
    void shouldThrowExceptionWhenProductNotFound() {
        
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        Exception exception = assertThrows(DataNotFoundException.class,
            () -> productService.findById(1L));
        
        assertEquals("Produto não encontrado", exception.getMessage());
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("Deve listar produtos com paginação")
    void shouldFindAllProductsWithPagination() {
        
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findAll(pageable)).thenReturn(productPage);

        
        Page<ProductResponseDTO> result = productService.findAll(pageable);

        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Produto Teste", result.getContent().get(0).getNome());

        verify(productRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Deve atualizar produto com sucesso")
    void shouldUpdateProductSuccessfully() throws DataNotFoundException {
        
        ProductRequestDTO updateDTO = new ProductRequestDTO();
        updateDTO.setNome("Produto Atualizado");
        updateDTO.setDescricao("Nova descrição");
        updateDTO.setTipo("Nova Categoria");
        updateDTO.setResponsavelId(1L);
        updateDTO.setStatus(DataStatus.ATIVO);

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.existsByNome("Produto Atualizado")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        
        ProductResponseDTO result = productService.updateProduct(1L, updateDTO);

        
        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(userRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve desativar produto (exclusão lógica)")
    void shouldDeactivateProduct() {
        
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        
        productService.deleteProduct(1L);

        
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve ativar produto com sucesso")
    void shouldActivateProductSuccessfully() {
        
        testProduct.setStatus(DataStatus.INATIVO);
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        
        ProductResponseDTO result = productService.activateProduct(1L);

        
        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve buscar produtos por responsável")
    void shouldFindProductsByResponsavel() {
        
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByResponsavelId(1L, pageable)).thenReturn(productPage);

        Page<ProductResponseDTO> result = productService.findByResponsavel(1L, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("testuser", result.getContent().get(0).getResponsavel().getUsername());

        verify(productRepository).findByResponsavelId(1L, pageable);
    }

    @Test
    @DisplayName("Deve contar produtos por status")
    void shouldCountProductsByStatus() {
        when(productRepository.countByStatus(DataStatus.ATIVO)).thenReturn(5);

        long count = productService.countByStatus(DataStatus.ATIVO);

        assertEquals(5L, count);
        verify(productRepository).countByStatus(DataStatus.ATIVO);
    }

    @Test
    @DisplayName("Deve buscar produtos modificados recentemente")
    void shouldFindRecentlyModifiedProducts() {
        List<Product> products = Arrays.asList(testProduct);
        when(productRepository.buscarProdutosPorStatusAndLimit(DataStatus.ATIVO, PageRequest.of(0,5))).thenReturn(products);

        List<ProductResponseDTO> result = productService.findRecentlyModified(5, DataStatus.ATIVO);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Produto Teste", result.get(0).getNome());

        verify(productRepository).buscarProdutosPorStatusAndLimit(DataStatus.ATIVO, PageRequest.of(0,5));
    }

    @Test
    @DisplayName("Deve buscar tipos únicos de produtos")
    void shouldFindDistinctProductTypes() {
        
        List<String> tipos = Arrays.asList("Categoria A", "Categoria B", "Categoria C");
        when(productRepository.findDistinctTipos()).thenReturn(tipos);

        List<String> result = productService.findDistinctTipos();

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Categoria A"));
        assertTrue(result.contains("Categoria B"));
        assertTrue(result.contains("Categoria C"));

        verify(productRepository).findDistinctTipos();
    }

    @Test
    @DisplayName("Deve retornar estatísticas de produtos")
    void shouldGetProductStats() {
        
        when(productRepository.count()).thenReturn(10L);
        when(productRepository.countByStatus(DataStatus.ATIVO)).thenReturn(8);
        when(productRepository.countByStatus(DataStatus.INATIVO)).thenReturn(2);
        when(productRepository.findDistinctTipos()).thenReturn(Arrays.asList("Tipo A", "Tipo B"));

        
        ProductStatsDTO stats = productService.getProductStats();

        assertNotNull(stats);
        assertEquals(10, stats.getTotalProducts());
        assertEquals(8, stats.getActiveProducts());
        assertEquals(2, stats.getInactiveProducts());
        assertEquals(2, stats.getTotalTipos());

        verify(productRepository).count();
        verify(productRepository).countByStatus(DataStatus.ATIVO);
        verify(productRepository).countByStatus(DataStatus.INATIVO);
        verify(productRepository).findDistinctTipos();
    }

    @Test
    @DisplayName("Deve buscar produtos com filtros múltiplos")
    void shouldFindProductsWithMultipleFilters() {
        
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findWithFilters("Produto", "Categoria", DataStatus.ATIVO, pageable))
            .thenReturn(productPage);

        
        Page<ProductResponseDTO> result = productService.findWithFilters(
            "Produto", "Categoria", DataStatus.ATIVO, pageable);

        
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());

        verify(productRepository).findWithFilters("Produto", "Categoria", DataStatus.ATIVO, pageable);
    }
}

