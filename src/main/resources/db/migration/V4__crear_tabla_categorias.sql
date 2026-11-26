-- Opcional: Si prefieres una tabla dedicada para las categorías en lugar de un campo de texto simple
CREATE TABLE categorias (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(100) NOT NULL UNIQUE
);

-- Agregar relación en productos (si manejas tabla relacional, o puedes actualizar la columna categoria existente)
ALTER TABLE productos ADD COLUMN categoria_id INT;