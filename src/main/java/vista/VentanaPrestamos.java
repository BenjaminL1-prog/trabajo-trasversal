package vista;

import dao.EstudianteDAO;
import dao.LibroDAO;
import dao.PrestamoDAO;
import modelo.Estudiante;
import modelo.Libro;
import modelo.Prestamo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaPrestamos extends JFrame {

    private JTable tablaPrestamos;
    private DefaultTableModel modeloTabla;

    private PrestamoDAO prestamoDAO;
    private EstudianteDAO estudianteDAO;
    private LibroDAO libroDAO;

    public VentanaPrestamos() {
        prestamoDAO = new PrestamoDAO();
        estudianteDAO = new EstudianteDAO();
        libroDAO = new LibroDAO();

        setTitle("Biblioteca Escolar - Préstamos y devoluciones");
        setSize(1050, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(
                new Object[]{
                        "ID Préstamo", "ID Estudiante", "ID Libro",
                        "Fecha préstamo", "Fecha devolución", "Estado"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaPrestamos = new JTable(modeloTabla);
        tablaPrestamos.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablaPrestamos.setAutoCreateRowSorter(true);

        JButton botonRegistrar = new JButton("Registrar préstamo");
        JButton botonDevolver = new JButton("Registrar devolución");
        JButton botonActualizar = new JButton("Actualizar lista");
        JButton botonCerrar = new JButton("Cerrar");

        botonRegistrar.addActionListener(e -> registrarPrestamo());
        botonDevolver.addActionListener(e -> registrarDevolucion());
        botonActualizar.addActionListener(e -> cargarPrestamos());
        botonCerrar.addActionListener(e -> dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.add(botonRegistrar);
        panelBotones.add(botonDevolver);
        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrar);

        JLabel titulo = new JLabel(
                "GESTIÓN DE PRÉSTAMOS Y DEVOLUCIONES",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tablaPrestamos), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarPrestamos();
    }

    private void registrarPrestamo() {
        List<Estudiante> estudiantes =
                estudianteDAO.listarEstudiantes();

        List<Libro> libros = libroDAO.listarLibros();

        if (estudiantes.isEmpty()) {
            mostrarAviso("No hay estudiantes registrados.");
            return;
        }

        if (libros.isEmpty()) {
            mostrarAviso("No hay libros registrados.");
            return;
        }

        JComboBox<Estudiante> comboEstudiantes = new JComboBox<>();
        for (Estudiante estudiante : estudiantes) {
            comboEstudiantes.addItem(estudiante);
        }

        JComboBox<Libro> comboLibros = new JComboBox<>();
        for (Libro libro : libros) {
            comboLibros.addItem(libro);
        }

        JPanel formulario = new JPanel(new GridLayout(2, 2, 8, 8));
        formulario.add(new JLabel("Estudiante:"));
        formulario.add(comboEstudiantes);
        formulario.add(new JLabel("Libro:"));
        formulario.add(comboLibros);

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Registrar préstamo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        Estudiante estudiante =
                (Estudiante) comboEstudiantes.getSelectedItem();

        Libro libro = (Libro) comboLibros.getSelectedItem();

        if (estudiante == null || libro == null) {
            mostrarAviso("Selecciona un estudiante y un libro.");
            return;
        }

        if (libro.getStock() <= 0) {
            mostrarAviso("El libro seleccionado no tiene ejemplares disponibles.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Registrar el préstamo de \"" + libro.getTitulo()
                        + "\" para " + estudiante.getNombre() + "?",
                "Confirmar préstamo",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (prestamoDAO.registrarPrestamo(
                estudiante.getId(), libro.getId())) {
            JOptionPane.showMessageDialog(
                    this, "Préstamo registrado correctamente."
            );
            cargarPrestamos();
        } else {
            mostrarAviso(
                    "No se pudo registrar el préstamo. Puede que no haya stock disponible o exista un problema con los datos."
            );
        }
    }

    private void registrarDevolucion() {
        int filaSeleccionada = tablaPrestamos.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona un préstamo de la tabla.");
            return;
        }

        int filaModelo = tablaPrestamos.convertRowIndexToModel(
                filaSeleccionada
        );

        int idPrestamo = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        String estado = modeloTabla.getValueAt(
                filaModelo, 5
        ).toString();

        if ("Devuelto".equals(estado)) {
            mostrarAviso("Este préstamo ya está marcado como devuelto.");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Confirmas la devolución del préstamo #" + idPrestamo + "?",
                "Confirmar devolución",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (prestamoDAO.registrarDevolucion(idPrestamo)) {
            JOptionPane.showMessageDialog(
                    this, "Devolución registrada correctamente."
            );
            cargarPrestamos();
        } else {
            mostrarAviso(
                    "No se pudo registrar la devolución. Actualiza la lista e inténtalo de nuevo."
            );
        }
    }

    private void cargarPrestamos() {
        modeloTabla.setRowCount(0);

        List<Prestamo> prestamos = prestamoDAO.listarPrestamos();

        for (Prestamo prestamo : prestamos) {
            modeloTabla.addRow(new Object[]{
                    prestamo.getId(),
                    prestamo.getIdEstudiante(),
                    prestamo.getIdLibro(),
                    prestamo.getFechaPrestamo(),
                    prestamo.getFechaDevolucion() == null
                            ? "Pendiente"
                            : prestamo.getFechaDevolucion(),
                    prestamo.isDevuelto() ? "Devuelto" : "Pendiente"
            });
        }
    }

    private void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(
                this, mensaje, "Información",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
