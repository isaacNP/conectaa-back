package com.example.springproject.model;

import com.example.springproject.enums.DataStatus;
import com.example.springproject.enums.ProductType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 2, max = 100, message = "Nome deve ter entre 2 e 100 caracteres")
    @Column(nullable = false)
    private String nome;

    @Size(max = 500, message = "Descrição deve ter no máximo 500 caracteres")
    @Column(length = 500)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id", nullable = false)
    @NotNull(message = "Responsável é obrigatório")
    private User responsavel;

    @Column(name = "data_criacao", nullable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_modificacao", nullable = false)
    private LocalDateTime dataModificacao;

    @NotBlank(message = "Tipo/Categoria é obrigatório")
    @Size(min = 2, max = 50, message = "Tipo deve ter entre 2 e 50 caracteres")
    @Column(nullable = false)
    private String tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DataStatus status;

    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
        dataModificacao = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        dataModificacao = LocalDateTime.now();
    }

    // Construtor personalizado para criação com dados básicos
    public Product(String nome, String descricao, User responsavel, String tipo) {
        this.nome = nome;
        this.descricao = descricao;
        this.responsavel = responsavel;
        this.tipo = tipo;
        this.status = DataStatus.ATIVO;
    }
}

