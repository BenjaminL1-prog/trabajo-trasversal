package dao;

import conexion.ConexionBD;
import modelo.Libro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    public List<Libro> listarLibros() {
        List<Libro> libros = new ArrayList<>();

        String sql = "SELECT id, titulo, autor, isbn, editorial, stock, id_categoria "
                + "FROM libros ORDER BY id";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    Libro libro = new Libro(
                            resultado.getInt("id"),
                            resultado.getString("titulo"),
                            resultado.getString("autor"),
                            resultado.getString("isbn"),
                            resultado.getString("editorial"),
                            resultado.getInt("stock"),
                            resultado.getInt("id_categoria")
                    );

                    libros.add(libro);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar los libros.");
            System.err.println("SQLState: " + e.getSQLState());
        }

        return libros;
    }

    public boolean registrarLibro(Libro libro) {
        String sql = "INSERT INTO libros "
                + "(titulo, autor, isbn, editorial, stock, id_categoria) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, libro.getTitulo());
                sentencia.setString(2, libro.getAutor());
                sentencia.setString(3, libro.getIsbn());
                sentencia.setString(4, libro.getEditorial());
                sentencia.setInt(5, libro.getStock());
                sentencia.setInt(6, libro.getIdCategoria());

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar el libro.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean actualizarLibro(Libro libro, int stockOriginal) {
        String sql = "UPDATE libros SET titulo = ?, autor = ?, isbn = ?, "
                + "editorial = ?, stock = ?, id_categoria = ? WHERE id = ? AND stock = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, libro.getTitulo());
                sentencia.setString(2, libro.getAutor());
                sentencia.setString(3, libro.getIsbn());
                sentencia.setString(4, libro.getEditorial());
                sentencia.setInt(5, libro.getStock());
                sentencia.setInt(6, libro.getIdCategoria());
                sentencia.setInt(7, libro.getId());
                sentencia.setInt(8, stockOriginal);

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar el libro.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean eliminarLibro(int id) {
        String sql = "DELETE FROM libros WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setInt(1, id);

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar el libro.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }
}
