-- Datos inventados, solo para una base de desarrollo aislada.
USE biblioteca_escolar;
INSERT INTO categorias (nombre)
SELECT 'Narrativa de ejemplo' WHERE NOT EXISTS (SELECT 1 FROM categorias WHERE nombre = 'Narrativa de ejemplo');
INSERT INTO estudiantes (nombre, rut, curso, correo)
SELECT 'Estudiante Demo', 'DEMO-EST-1', 'Curso Demo', 'estudiante@example.invalid'
WHERE NOT EXISTS (SELECT 1 FROM estudiantes WHERE rut = 'DEMO-EST-1');
INSERT INTO libros (titulo, autor, isbn, editorial, stock, id_categoria)
SELECT 'El archivo de las estrellas', 'Autor ficticio', 'DEMO-ISBN-1', 'Editorial Demo', 3, id
FROM categorias WHERE nombre = 'Narrativa de ejemplo'
AND NOT EXISTS (SELECT 1 FROM libros WHERE isbn = 'DEMO-ISBN-1');
