package vista;

import dao.LibroDAO;
import modelo.Libro;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaEstudiante extends JFrame {

    private JTable tablaLibros;
    private DefaultTableModel modeloTabla;
    private LibroDAO libroDAO;

    public VentanaEstudiante(String nombreUsuario) {
        libroDAO = new LibroDAO();

        setTitle("Biblioteca Escolar - Catálogo de libros");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel(
                "CATÁLOGO DE LIBROS",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel bienvenida = new JLabel(
                "Bienvenido/a, " + nombreUsuario,
                SwingConstants.CENTER
        );
        bienvenida.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.setBorder(
                BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );
        encabezado.add(titulo);
        encabezado.add(bienvenida);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                        "Título", "Autor", "Editorial", "Stock disponible"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaLibros = new JTable(modeloTabla);
        tablaLibros.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablaLibros.setAutoCreateRowSorter(true);

        JButton botonActualizar = new JButton("Actualizar catálogo");
        JButton botonCerrarSesion = new JButton("Cerrar sesión");

        botonActualizar.addActionListener(e -> cargarLibros());

        botonCerrarSesion.addActionListener(e -> {
            VentanaLogin ventana = new VentanaLogin();
            ventana.setVisible(true);
            dispose();
        });

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrarSesion);

        add(encabezado, BorderLayout.NORTH);
        add(new JScrollPane(tablaLibros), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarLibros();
    }

    private void cargarLibros() {
        modeloTabla.setRowCount(0);

        List<Libro> libros = libroDAO.listarLibros();

        for (Libro libro : libros) {
            modeloTabla.addRow(new Object[]{
                    libro.getTitulo(),
                    libro.getAutor(),
                    libro.getEditorial(),
                    libro.getStock()
            });
        }

        if (libros.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "No hay libros registrados o no fue posible cargar el catálogo.",
                    "Catálogo",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
