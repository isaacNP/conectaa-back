package com.example.springproject.service;

import com.example.springproject.dto.ProductRequestDTO;
import com.example.springproject.dto.ProductResponseDTO;
import com.example.springproject.dto.ProductStatsDTO;
import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.ProductType;
import com.example.springproject.exceptions.BusinessException;
import com.example.springproject.exceptions.DataNotFoundException;
import com.example.springproject.mapper.ProductMapper;
import com.example.springproject.model.Product;
import com.example.springproject.model.User;
import com.example.springproject.repository.ProductRepository;
import com.example.springproject.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public ProductResponseDTO createProduct(ProductRequestDTO productRequestDTO) throws DataNotFoundException, BusinessException {

        Long responsavelId = productRequestDTO.getResponsavelId();
        validateNewProduct(responsavelId, productRequestDTO.getNome());

        Product product = new Product();
        product.setNome(productRequestDTO.getNome());
        product.setDescricao(productRequestDTO.getDescricao());
        product.setTipo(productRequestDTO.getTipo());
        product.setResponsavel(new User(responsavelId));
        product.setStatus(productRequestDTO.getStatus() != null ? 
            productRequestDTO.getStatus() : DataStatus.ATIVO);
        
        Product savedProduct = productRepository.save(product);
        return ProductMapper.toDTO(savedProduct);
    }

    private void validateNewProduct(Long responsavelId, String nome) throws BusinessException, DataNotFoundException {
        userRepository.findById(responsavelId)
                .orElseThrow(() -> new DataNotFoundException("Responsável não encontrado"));

        if (productRepository.existsByNome(nome)) {
            throw new BusinessException("Já existe um produto com este nome");
        }
    }

    public ProductResponseDTO findById(Long id) throws DataNotFoundException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Produto não encontrado"));

        return ProductMapper.toDTO(product);
    }

    public Page<ProductResponseDTO> findAll(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(ProductMapper::toDTO);
    }

    public Page<ProductResponseDTO> findByResponsavel(Long responsavelId, Pageable pageable) {
        return productRepository.findByResponsavelId(responsavelId, pageable)
                .map(ProductMapper::toDTO);
    }

    public Page<ProductResponseDTO> findWithFilters(String nome, String tipo,
                                                    DataStatus status, Pageable pageable) {
        return productRepository.findWithFilters(nome, tipo, status, pageable)
                .map(ProductMapper::toDTO);
    }

    @Transactional
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO productRequestDTO) throws DataNotFoundException {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Produto não encontrado"));

        if (!product.getNome().equals(productRequestDTO.getNome()) &&
            productRepository.existsByNome(productRequestDTO.getNome())) {
            throw new RuntimeException("Já existe um produto com este nome");
        }

        User responsavel = userRepository.findById(productRequestDTO.getResponsavelId())
                .orElseThrow(() -> new RuntimeException("Responsável não encontrado"));

        product.setNome(productRequestDTO.getNome());
        product.setDescricao(productRequestDTO.getDescricao());
        product.setTipo(productRequestDTO.getTipo());
        product.setResponsavel(responsavel);
        product.setStatus(productRequestDTO.getStatus());
        product.setDataModificacao(LocalDateTime.now());

        Product savedProduct = productRepository.save(product);
        return ProductMapper.toDTO(savedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        
        product.setStatus(DataStatus.INATIVO);
        product.setDataModificacao(LocalDateTime.now());
        productRepository.save(product);
    }

    @Transactional
    public ProductResponseDTO activateProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        
        product.setStatus(DataStatus.ATIVO);
        product.setDataModificacao(LocalDateTime.now());
        Product savedProduct = productRepository.save(product);
        return ProductMapper.toDTO(savedProduct);
    }

    public long countByStatus(DataStatus status) {
        return productRepository.countByStatus(status);
    }

    public List<ProductResponseDTO> findRecentlyModified(Integer limit, DataStatus status) {

        return productRepository.buscarProdutosPorStatusAndLimit(status, PageRequest.of(0, limit))
                .stream()
                .map(ProductMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<String> findDistinctTipos() {
        return productRepository.findDistinctTipos();
    }

    public ProductStatsDTO getProductStats() {
        Integer totalProducts = (int) productRepository.count();
        Integer activeProducts = productRepository.countByStatus(DataStatus.ATIVO);
        Integer inactiveProducts = productRepository.countByStatus(DataStatus.INATIVO);
        List<String> tipos = productRepository.findDistinctTipos();

        LocalDateTime today = LocalDate.now().atStartOfDay();
        Integer qtdLastUpdateToday = (int) productRepository.getQtdToUpdateToday(today, today.plusDays(1)).intValue();

        return new ProductStatsDTO(totalProducts, activeProducts, inactiveProducts, tipos.size(), qtdLastUpdateToday);
    }

    public Page<ProductResponseDTO> findAllProducts(String nome, String tipo, DataStatus status, Pageable pageable) {
        if (nome != null || tipo != null || status != null ) {
            return findWithFilters(nome, tipo, status, pageable);
        } else {
            return findAll(pageable);
        }
    }

}

