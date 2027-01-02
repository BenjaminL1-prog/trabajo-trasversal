package dao;

import conexion.ConexionBD;
import modelo.Categoria;
import modelo.Estudiante;
import modelo.Libro;
import modelo.Prestamo;
import seguridad.Contrasenas;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class BibliotecaIT {
    private final CategoriaDAO categorias = new CategoriaDAO();
    private final EstudianteDAO estudiantes = new EstudianteDAO();
    private final LibroDAO libros = new LibroDAO();
    private final PrestamoDAO prestamos = new PrestamoDAO();
    private final String etiqueta = "IT-" + UUID.randomUUID();
    private int categoriaId, estudianteId, libroId;

    @BeforeAll
    static void comprobarBaseAislada() throws Exception {
        assertEquals("true", System.getenv("BIBLIOTECA_INTEGRATION_TEST"),
                "Ejecutar únicamente en una base de pruebas aislada");
        try (Connection c = ConexionBD.obtenerConexion()) {
            assertTrue(c.isValid(5));
        }
    }

    @BeforeEach
    void preparar() {
        assertTrue(categorias.registrarCategoria(etiqueta));
        categoriaId = categorias.listarCategorias().stream().filter(c -> etiqueta.equals(c.getNombre()))
                .findFirst().orElseThrow().getId();
        assertTrue(estudiantes.registrarEstudiante(new Estudiante(0, etiqueta, etiqueta.substring(0, 29),
                "Demo", "test@example.invalid")));
        estudianteId = estudiantes.listarEstudiantes().stream().filter(e -> etiqueta.equals(e.getNombre()))
                .findFirst().orElseThrow().getId();
        assertTrue(libros.registrarLibro(new Libro(0, etiqueta, "Autor ficticio", etiqueta.substring(0, 31),
                "Editorial ficticia", 1, categoriaId)));
        libroId = libros.listarLibros().stream().filter(l -> etiqueta.equals(l.getTitulo())).findFirst().orElseThrow().getId();
    }

    @AfterEach
    void limpiar() throws Exception {
        // Eliminar únicamente filas de esta prueba.
        try (Connection c = ConexionBD.obtenerConexion()) {
            if (libroId > 0) {
                try (PreparedStatement s = c.prepareStatement("DELETE FROM prestamos WHERE id_libro = ?")) {
                    s.setInt(1, libroId);
                    s.executeUpdate();
                }
                libros.eliminarLibro(libroId);
            }
            if (estudianteId > 0) estudiantes.eliminarEstudiante(estudianteId);
            if (categoriaId > 0) categorias.eliminarCategoria(categoriaId);
            try (PreparedStatement s = c.prepareStatement("DELETE FROM usuarios WHERE rut = ?")) {
                s.setString(1, etiqueta.substring(0, 29));
                s.executeUpdate();
            }
        }
    }

    @Test
    void crudCatalogoYRestriccionesRelacionales() {
        assertTrue(categorias.actualizarCategoria(new Categoria(categoriaId, etiqueta + "-edit")));
        assertTrue(categorias.listarCategorias().stream().anyMatch(c ->
                c.getId() == categoriaId && c.getNombre().equals(etiqueta + "-edit")));
        assertTrue(estudiantes.actualizarEstudiante(new Estudiante(estudianteId, etiqueta, etiqueta.substring(0,29),
                "Curso nuevo", "edit@example.invalid")));
        assertTrue(estudiantes.listarEstudiantes().stream().anyMatch(e ->
                e.getId() == estudianteId && e.getCurso().equals("Curso nuevo")));
        Libro anterior = libro();
        assertTrue(libros.actualizarLibro(new Libro(libroId, etiqueta + "-edit", anterior.getAutor(),
                anterior.getIsbn(), anterior.getEditorial(), 2, categoriaId), 1));
        assertEquals(2, libro().getStock());
        assertFalse(libros.registrarLibro(new Libro(0, "Duplicado", "Autor", anterior.getIsbn(),
                "Editorial", 1, categoriaId)));
        assertFalse(libros.registrarLibro(new Libro(0, "Invalido", "Autor", "INVALID-" + UUID.randomUUID().toString().substring(0,8),
                "Editorial", -1, categoriaId)));
        assertFalse(categorias.eliminarCategoria(categoriaId));
        assertTrue(libros.eliminarLibro(libroId));
        assertTrue(estudiantes.eliminarEstudiante(estudianteId));
        assertTrue(categorias.eliminarCategoria(categoriaId));
        libroId = estudianteId = categoriaId = 0;
    }

    @Test
    void prestaYDevuelveSinDuplicarStock() {
        assertTrue(prestamos.registrarPrestamo(estudianteId, libroId));
        assertEquals(0, libro().getStock());
        assertFalse(prestamos.registrarPrestamo(estudianteId, libroId));
        Prestamo prestamo = prestamosDelLibro().get(0);
        assertFalse(prestamo.isDevuelto());
        assertNull(prestamo.getFechaDevolucion());
        assertFalse(libros.eliminarLibro(libroId));
        assertFalse(estudiantes.eliminarEstudiante(estudianteId));
        assertTrue(prestamos.registrarDevolucion(prestamo.getId()));
        assertFalse(prestamos.registrarDevolucion(prestamo.getId()));
        assertEquals(1, libro().getStock());
        assertTrue(prestamosDelLibro().get(0).isDevuelto());
        assertNotNull(prestamosDelLibro().get(0).getFechaDevolucion());
    }

    @Test
    void prestamoInvalidoNoConsumeStock() {
        assertFalse(prestamos.registrarPrestamo(-1, libroId));
        assertEquals(1, libro().getStock());
        assertTrue(prestamosDelLibro().isEmpty());
    }

    @Test
    void dosPrestamosYDosDevolucionesConcurrentesNoDescuadranStock() throws Exception {
        assertEquals(1, competir(() -> prestamos.registrarPrestamo(estudianteId, libroId)));
        assertEquals(0, libro().getStock());
        assertEquals(1, prestamosDelLibro().size());
        int id = prestamosDelLibro().get(0).getId();
        assertEquals(1, competir(() -> prestamos.registrarDevolucion(id)));
        assertEquals(1, libro().getStock());
    }

    @Test
    void edicionDeStockDesactualizadaNoPisaUnPrestamo() {
        Libro original = libro();
        assertTrue(prestamos.registrarPrestamo(estudianteId, libroId));
        assertFalse(libros.actualizarLibro(original, 1));
        assertEquals(0, libro().getStock());
    }

    @Test
    void loginValidaHashYRol() throws Exception {
        char[] clave = "exclusivamente-prueba-login".toCharArray();
        String rut = etiqueta.substring(0, 29);
        try (Connection c = ConexionBD.obtenerConexion();
             PreparedStatement s = c.prepareStatement(
                     "INSERT INTO usuarios (nombre,rut,correo,rol,password_hash) VALUES (?,?,?,?,?)")) {
            s.setString(1, "Usuario Demo");
            s.setString(2, rut);
            s.setString(3, "login@example.invalid");
            s.setString(4, "estudiante");
            s.setString(5, Contrasenas.generar(clave));
            assertEquals(1, s.executeUpdate());
        }
        UsuarioDAO dao = new UsuarioDAO();
        assertNotNull(dao.iniciarSesion(rut, clave));
        assertEquals("estudiante", dao.iniciarSesion(rut, clave).getRol());
        assertNull(dao.iniciarSesion(rut, "incorrecta".toCharArray()));
        assertNull(dao.iniciarSesion("' OR 1=1 --", clave));
    }

    private Libro libro() {
        return libros.listarLibros().stream().filter(l -> l.getId() == libroId).findFirst().orElseThrow();
    }

    private List<Prestamo> prestamosDelLibro() {
        return prestamos.listarPrestamos().stream().filter(p -> p.getIdLibro() == libroId).toList();
    }

    private int competir(Callable<Boolean> operacion) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        try {
            Callable<Boolean> tarea = () -> { inicio.await(); return operacion.call(); };
            Future<Boolean> a = executor.submit(tarea);
            Future<Boolean> b = executor.submit(tarea);
            inicio.countDown();
            return (a.get(10, TimeUnit.SECONDS) ? 1 : 0) + (b.get(10, TimeUnit.SECONDS) ? 1 : 0);
        } finally {
            executor.shutdownNow();
        }
    }
}
