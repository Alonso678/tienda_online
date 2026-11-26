CREATE TABLE productos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    costo_mayoreo NUMERIC(10,2) NOT NULL,
    precio_publico NUMERIC(10,2) NOT NULL,
    stock_disponible INT NOT NULL DEFAULT 0,
    es_sobre_pedido BOOLEAN NOT NULL DEFAULT TRUE,
    categoria VARCHAR(50) NOT NULL,
    imagen_url VARCHAR(255)
);

CREATE TABLE ordenes (
    id BIGSERIAL PRIMARY KEY,
    cliente_nombre VARCHAR(150) NOT NULL,
    cliente_telefono VARCHAR(50) NOT NULL,
    tipo_orden VARCHAR(30) NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_ANTICIPO',
    total NUMERIC(10,2) NOT NULL,
    anticipo NUMERIC(10,2) NOT NULL,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE detalle_orden (
    id BIGSERIAL PRIMARY KEY,
    orden_id BIGINT REFERENCES ordenes(id) ON DELETE CASCADE,
    producto_id BIGINT REFERENCES productos(id),
    cantidad INT NOT NULL,
    precio_unitario NUMERIC(10,2) NOT NULL
);

-- Datos iniciales de prueba
INSERT INTO productos (nombre, descripcion, costo_mayoreo, precio_publico, stock_disponible, es_sobre_pedido, categoria, imagen_url) 
VALUES 
('Powerbank 10,000 mAh Carga Rapida', 'Bateria portatil compacta con puertos USB y USB-C de carga rapida.', 200.00, 450.00, 2, FALSE, 'Carga', 'https://images.unsplash.com/photo-1609592424155-27aa34091c6e?auto=format&fit=crop&q=80&w=500'),
('Audifonos Inalambricos TWS Minimalistas', 'Diseno ergonomico, cancelacion de ruido pasiva y estuche tactil.', 150.00, 400.00, 4, FALSE, 'Audio', 'https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&q=80&w=500'),
('Hub USB-C Multipuerto 7 en 1', 'Ideal para laptops, puertos HDMI 4K, USB 3.0 y lector de tarjetas.', 180.00, 450.00, 0, TRUE, 'Computo', 'https://images.unsplash.com/photo-1541807084-5c52b6b3adef?auto=format&fit=crop&q=80&w=500'),
('Soporte de Celular Antivivbracion Moto', 'Aluminio reforzado para manillar de motocicleta con seguro.', 120.00, 300.00, 1, FALSE, 'Motociclismo', 'https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?auto=format&fit=crop&q=80&w=500');
