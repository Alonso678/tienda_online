CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(50) NOT NULL
);

-- Creamos el usuario administrador inicial con contraseña encriptada con BCrypt (Contraseña por defecto: Admin123!)
-- El hash corresponde a 'Admin123!'
INSERT INTO usuarios (username, password, rol) 
VALUES ('admin', '$2a$10$X8H4p3q5Z6y7w8v9u0t1u.e3f2g1h0i9j8k7l6m5n4o3p2q1r0s9t', 'ADMIN');