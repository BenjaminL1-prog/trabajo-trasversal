package vista;

import dao.CategoriaDAO;
import modelo.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaCategorias extends JFrame {

    private JTable tablaCategorias;
    private DefaultTableModel modeloTabla;
    private CategoriaDAO categoriaDAO;

    public VentanaCategorias() {
        categoriaDAO = new CategoriaDAO();

        setTitle("Biblioteca Escolar - Administración de categorías");
        setSize(650, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Nombre de categoría"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaCategorias = new JTable(modeloTabla);
        tablaCategorias.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JButton botonRegistrar = new JButton("Registrar categoría");
        JButton botonEditar = new JButton("Editar categoría");
        JButton botonEliminar = new JButton("Eliminar categoría");
        JButton botonActualizar = new JButton("Actualizar lista");
        JButton botonCerrar = new JButton("Cerrar");

        botonRegistrar.addActionListener(e -> registrarCategoria());
        botonEditar.addActionListener(e -> editarCategoria());
        botonEliminar.addActionListener(e -> eliminarCategoria());
        botonActualizar.addActionListener(e -> cargarCategorias());
        botonCerrar.addActionListener(e -> dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.add(botonRegistrar);
        panelBotones.add(botonEditar);
        panelBotones.add(botonEliminar);
        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrar);

        JLabel titulo = new JLabel(
                "CATEGORÍAS REGISTRADAS",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tablaCategorias), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarCategorias();
    }

    private void registrarCategoria() {
        String nombre = JOptionPane.showInputDialog(
                this, "Ingresa el nombre de la nueva categoría:"
        );

        if (nombre == null) {
            return;
        }

        nombre = nombre.trim();

        if (nombre.isEmpty()) {
            mostrarAviso("El nombre de la categoría no puede estar vacío.");
            return;
        }

        if (categoriaDAO.registrarCategoria(nombre)) {
            JOptionPane.showMessageDialog(
                    this, "Categoría registrada correctamente."
            );
            cargarCategorias();
        } else {
            mostrarError("No se pudo registrar la categoría.");
        }
    }

    private void editarCategoria() {
        int filaSeleccionada = tablaCategorias.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona una categoría para editarla.");
            return;
        }

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaSeleccionada, 0).toString()
        );

        String nombreActual = modeloTabla.getValueAt(
                filaSeleccionada, 1
        ).toString();

        String nuevoNombre = JOptionPane.showInputDialog(
                this,
                "Ingresa el nuevo nombre:",
                nombreActual
        );

        if (nuevoNombre == null) {
            return;
        }

        nuevoNombre = nuevoNombre.trim();

        if (nuevoNombre.isEmpty()) {
            mostrarAviso("El nombre de la categoría no puede estar vacío.");
            return;
        }

        Categoria categoria = new Categoria(id, nuevoNombre);

        if (categoriaDAO.actualizarCategoria(categoria)) {
            JOptionPane.showMessageDialog(
                    this, "Categoría actualizada correctamente."
            );
            cargarCategorias();
        } else {
            mostrarError("No se pudo actualizar la categoría.");
        }
    }

    private void eliminarCategoria() {
        int filaSeleccionada = tablaCategorias.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona una categoría para eliminarla.");
            return;
        }

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaSeleccionada, 0).toString()
        );

        String nombre = modeloTabla.getValueAt(
                filaSeleccionada, 1
        ).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar la categoría \"" + nombre + "\"?\n"
                        + "No se podrá eliminar si tiene libros asociados.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (categoriaDAO.eliminarCategoria(id)) {
            JOptionPane.showMessageDialog(
                    this, "Categoría eliminada correctamente."
            );
            cargarCategorias();
        } else {
            mostrarError(
                    "No se pudo eliminar la categoría. Puede tener libros asociados."
            );
        }
    }

    private void cargarCategorias() {
        modeloTabla.setRowCount(0);

        List<Categoria> categorias = categoriaDAO.listarCategorias();

        for (Categoria categoria : categorias) {
            modeloTabla.addRow(new Object[]{
                    categoria.getId(),
                    categoria.getNombre()
            });
        }
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Revisar datos",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
