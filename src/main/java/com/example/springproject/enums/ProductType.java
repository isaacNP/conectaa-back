package com.example.springproject.enums;

public enum ProductType {
    ELETRONICOS("Eletrônicos"),
    ELETRODOMESTICOS("Eletrodomésticos"),
    VESTUARIO("Vestuário"),
    PRODUTOS_BELEZA("Produtos de Beleza");

    private final String description;

    ProductType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}