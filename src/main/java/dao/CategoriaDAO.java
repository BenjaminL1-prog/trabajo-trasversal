package dao;

import conexion.ConexionBD;
import modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public List<Categoria> listarCategorias() {
        List<Categoria> categorias = new ArrayList<>();

        String sql = "SELECT id, nombre FROM categorias ORDER BY id";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery()) {

                while (resultado.next()) {
                    Categoria categoria = new Categoria(
                            resultado.getInt("id"),
                            resultado.getString("nombre")
                    );

                    categorias.add(categoria);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error al consultar las categorías.");
            System.err.println("SQLState: " + e.getSQLState());
        }

        return categorias;
    }

    public boolean registrarCategoria(String nombre) {
        String sql = "INSERT INTO categorias (nombre) VALUES (?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, nombre.trim());
                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al registrar la categoría.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean actualizarCategoria(Categoria categoria) {
        String sql = "UPDATE categorias SET nombre = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setString(1, categoria.getNombre().trim());
                sentencia.setInt(2, categoria.getId());

                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al actualizar la categoría.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }

    public boolean eliminarCategoria(int id) {
        String sql = "DELETE FROM categorias WHERE id = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                sentencia.setInt(1, id);
                return sentencia.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error al eliminar la categoría.");
            System.err.println("SQLState: " + e.getSQLState());
            return false;
        }
    }
}
