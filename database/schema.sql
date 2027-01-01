-- Instalación nueva de desarrollo. No elimina ni migra datos existentes.
CREATE DATABASE IF NOT EXISTS biblioteca_escolar
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE biblioteca_escolar;

CREATE TABLE IF NOT EXISTS categorias (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS estudiantes (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    rut VARCHAR(30) NOT NULL UNIQUE,
    curso VARCHAR(50) NOT NULL,
    correo VARCHAR(254) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS libros (
    id INT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(255) NOT NULL,
    autor VARCHAR(150) NOT NULL,
    isbn VARCHAR(32) NOT NULL UNIQUE,
    editorial VARCHAR(150) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0),
    id_categoria INT NOT NULL,
    CONSTRAINT fk_libro_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    rut VARCHAR(30) NOT NULL UNIQUE,
    correo VARCHAR(254) NOT NULL,
    rol ENUM('bibliotecario', 'estudiante') NOT NULL,
    password_hash VARCHAR(200) CHARACTER SET ascii COLLATE ascii_bin NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS prestamos (
    id INT PRIMARY KEY AUTO_INCREMENT,
    id_estudiante INT NOT NULL,
    id_libro INT NOT NULL,
    fecha_prestamo DATE NOT NULL,
    fecha_devolucion DATE DEFAULT NULL,
    devuelto BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_prestamo_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiantes(id) ON DELETE RESTRICT,
    CONSTRAINT fk_prestamo_libro FOREIGN KEY (id_libro) REFERENCES libros(id) ON DELETE RESTRICT,
    CONSTRAINT chk_devolucion CHECK (
        (devuelto = 0 AND fecha_devolucion IS NULL)
        OR (devuelto = 1 AND fecha_devolucion IS NOT NULL AND fecha_devolucion >= fecha_prestamo)
    ),
    INDEX idx_prestamo_estado (devuelto, fecha_prestamo)
) ENGINE=InnoDB;
