CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(500),
    responsavel_id BIGINT NOT NULL,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_modificacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVO',
    CONSTRAINT fk_products_responsavel FOREIGN KEY (responsavel_id) REFERENCES users(id) ON DELETE RESTRICT
);

-- Criar índices para melhor performance
CREATE INDEX idx_products_responsavel ON products(responsavel_id);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_tipo ON products(tipo);
CREATE INDEX idx_products_data_criacao ON products(data_criacao);

-- Inserir alguns produtos de exemplo
INSERT INTO products (nome, descricao, responsavel_id, tipo, status) VALUES 
('Produto A', 'Descrição do produto A', 1, 'Eletrônicos', 'ATIVO'),
('Produto B', 'Descrição do produto B', 1, 'Eletrodomésticos', 'ATIVO'),
('Produto C', 'Descrição do produto C', 2, 'Vestuário', 'INATIVO');

