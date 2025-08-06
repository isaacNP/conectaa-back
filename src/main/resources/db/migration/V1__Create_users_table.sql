CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'READ',
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Inserir usuário admin padrão (senha: 123456)
INSERT INTO users (username, password, email, role) VALUES 
('admin', '$2a$10$4C3OSkbAUY1xDpb9PiTduuSbsORgbuyeOZuXgFwhd7rx985fTJQoe', 'admin@example.com', 'ADMIN');

-- Inserir usuário read padrão (senha: 123456)
INSERT INTO users (username, password, email, role) VALUES 
('reader', '$2a$10$4C3OSkbAUY1xDpb9PiTduuSbsORgbuyeOZuXgFwhd7rx985fTJQoe', 'reader@example.com', 'READ');

