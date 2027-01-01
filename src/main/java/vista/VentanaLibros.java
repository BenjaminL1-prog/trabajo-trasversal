package vista;

import dao.LibroDAO;
import modelo.Libro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaLibros extends JFrame {

    private JTable tablaLibros;
    private DefaultTableModel modeloTabla;
    private LibroDAO libroDAO;

    public VentanaLibros() {
        libroDAO = new LibroDAO();

        setTitle("Biblioteca Escolar - Administración de libros");
        setSize(1050, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                        "ID", "Título", "Autor", "ISBN",
                        "Editorial", "Stock", "ID Categoría"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaLibros.setAutoCreateRowSorter(true);

        JButton botonRegistrar = new JButton("Registrar libro");
        JButton botonEditar = new JButton("Editar libro");
        JButton botonEliminar = new JButton("Eliminar libro");
        JButton botonActualizar = new JButton("Actualizar lista");
        JButton botonCerrar = new JButton("Cerrar");

        botonRegistrar.addActionListener(e -> registrarLibro());
        botonEditar.addActionListener(e -> editarLibro());
        botonEliminar.addActionListener(e -> eliminarLibro());
        botonActualizar.addActionListener(e -> cargarLibros());
        botonCerrar.addActionListener(e -> dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.add(botonRegistrar);
        panelBotones.add(botonEditar);
        panelBotones.add(botonEliminar);
        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrar);

        JLabel titulo = new JLabel(
                "LIBROS REGISTRADOS",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tablaLibros), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarLibros();
    }

    private void registrarLibro() {
        JTextField campoTitulo = new JTextField();
        JTextField campoAutor = new JTextField();
        JTextField campoISBN = new JTextField();
        JTextField campoEditorial = new JTextField();
        JTextField campoStock = new JTextField();
        JTextField campoCategoria = new JTextField();

        JPanel formulario = crearFormulario(
                campoTitulo, campoAutor, campoISBN,
                campoEditorial, campoStock, campoCategoria
        );

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Registrar nuevo libro",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String titulo = campoTitulo.getText().trim();
            String autor = campoAutor.getText().trim();
            String isbn = campoISBN.getText().trim();
            String editorial = campoEditorial.getText().trim();

            if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty()
                    || editorial.isEmpty()
                    || campoStock.getText().trim().isEmpty()
                    || campoCategoria.getText().trim().isEmpty()) {
                mostrarAviso("Completa todos los campos.");
                return;
            }

            int stock = Integer.parseInt(campoStock.getText().trim());
            int idCategoria = Integer.parseInt(campoCategoria.getText().trim());

            if (stock < 0 || idCategoria <= 0) {
                mostrarAviso("El stock no puede ser negativo y el ID de categoría debe ser positivo.");
                return;
            }

            Libro libro = new Libro(
                    0, titulo, autor, isbn, editorial, stock, idCategoria
            );

            if (libroDAO.registrarLibro(libro)) {
                JOptionPane.showMessageDialog(
                        this, "Libro registrado correctamente."
                );
                cargarLibros();
            } else {
                mostrarError(
                        "No se pudo registrar el libro. Comprueba que el ISBN no esté repetido y que la categoría exista."
                );
            }

        } catch (NumberFormatException e) {
            mostrarAviso("El stock y el ID de categoría deben ser números enteros.");
        }
    }

    private void editarLibro() {
        int filaSeleccionada = tablaLibros.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona un libro de la tabla para editarlo.");
            return;
        }

        int filaModelo = tablaLibros.convertRowIndexToModel(filaSeleccionada);

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        JTextField campoTitulo = new JTextField(
                modeloTabla.getValueAt(filaModelo, 1).toString()
        );
        JTextField campoAutor = new JTextField(
                modeloTabla.getValueAt(filaModelo, 2).toString()
        );
        JTextField campoISBN = new JTextField(
                modeloTabla.getValueAt(filaModelo, 3).toString()
        );
        JTextField campoEditorial = new JTextField(
                modeloTabla.getValueAt(filaModelo, 4).toString()
        );
        int stockOriginal = Integer.parseInt(modeloTabla.getValueAt(filaModelo, 5).toString());
        JTextField campoStock = new JTextField(Integer.toString(stockOriginal));
        JTextField campoCategoria = new JTextField(
                modeloTabla.getValueAt(filaModelo, 6).toString()
        );

        JPanel formulario = crearFormulario(
                campoTitulo, campoAutor, campoISBN,
                campoEditorial, campoStock, campoCategoria
        );

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Editar libro #" + id,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String titulo = campoTitulo.getText().trim();
            String autor = campoAutor.getText().trim();
            String isbn = campoISBN.getText().trim();
            String editorial = campoEditorial.getText().trim();

            if (titulo.isEmpty() || autor.isEmpty() || isbn.isEmpty()
                    || editorial.isEmpty()
                    || campoStock.getText().trim().isEmpty()
                    || campoCategoria.getText().trim().isEmpty()) {
                mostrarAviso("Completa todos los campos.");
                return;
            }

            int stock = Integer.parseInt(campoStock.getText().trim());
            int idCategoria = Integer.parseInt(campoCategoria.getText().trim());

            if (stock < 0 || idCategoria <= 0) {
                mostrarAviso("El stock no puede ser negativo y el ID de categoría debe ser positivo.");
                return;
            }

            Libro libro = new Libro(
                    id, titulo, autor, isbn, editorial, stock, idCategoria
            );

            if (libroDAO.actualizarLibro(libro, stockOriginal)) {
                JOptionPane.showMessageDialog(
                        this, "Libro actualizado correctamente."
                );
                cargarLibros();
            } else {
                mostrarError(
                        "No se pudo actualizar el libro. Actualiza la lista: el stock pudo cambiar, o el ISBN/categoría no son válidos."
                );
            }

        } catch (NumberFormatException e) {
            mostrarAviso("El stock y el ID de categoría deben ser números enteros.");
        }
    }

    private void eliminarLibro() {
        int filaSeleccionada = tablaLibros.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona un libro de la tabla para eliminarlo.");
            return;
        }

        int filaModelo = tablaLibros.convertRowIndexToModel(filaSeleccionada);

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        String titulo = modeloTabla.getValueAt(filaModelo, 1).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Estás seguro de que deseas eliminar el libro \""
                        + titulo + "\"?\nEsta acción no se puede deshacer.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (libroDAO.eliminarLibro(id)) {
            JOptionPane.showMessageDialog(
                    this, "Libro eliminado correctamente."
            );
            cargarLibros();
        } else {
            mostrarError(
                    "No se pudo eliminar el libro. Puede tener préstamos asociados o existir un problema con la base de datos."
            );
        }
    }

    private JPanel crearFormulario(
            JTextField campoTitulo,
            JTextField campoAutor,
            JTextField campoISBN,
            JTextField campoEditorial,
            JTextField campoStock,
            JTextField campoCategoria
    ) {
        JPanel formulario = new JPanel(new GridLayout(6, 2, 8, 8));

        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);

        formulario.add(new JLabel("Autor:"));
        formulario.add(campoAutor);

        formulario.add(new JLabel("ISBN:"));
        formulario.add(campoISBN);

        formulario.add(new JLabel("Editorial:"));
        formulario.add(campoEditorial);

        formulario.add(new JLabel("Stock inicial:"));
        formulario.add(campoStock);

        formulario.add(new JLabel("ID de categoría:"));
        formulario.add(campoCategoria);

        return formulario;
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Revisar datos", JOptionPane.WARNING_MESSAGE
        );
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Error", JOptionPane.ERROR_MESSAGE
        );
    }

    private void cargarLibros() {
        modeloTabla.setRowCount(0);

        List<Libro> libros = libroDAO.listarLibros();

        for (Libro libro : libros) {
            modeloTabla.addRow(new Object[]{
                    libro.getId(),
                    libro.getTitulo(),
                    libro.getAutor(),
                    libro.getIsbn(),
                    libro.getEditorial(),
                    libro.getStock(),
                    libro.getIdCategoria()
            });
        }

        if (libros.isEmpty()) {
            System.out.println("No se encontraron libros registrados.");
        }
    }
}
