package vista;

import dao.EstudianteDAO;
import modelo.Estudiante;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VentanaEstudiantes extends JFrame {

    private JTable tablaEstudiantes;
    private DefaultTableModel modeloTabla;
    private EstudianteDAO estudianteDAO;

    public VentanaEstudiantes() {
        estudianteDAO = new EstudianteDAO();

        setTitle("Biblioteca Escolar - Administración de estudiantes");
        setSize(900, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Nombre", "RUT", "Curso", "Correo"}, 0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tablaEstudiantes = new JTable(modeloTabla);
        tablaEstudiantes.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        tablaEstudiantes.setAutoCreateRowSorter(true);

        JButton botonRegistrar = new JButton("Registrar estudiante");
        JButton botonEditar = new JButton("Editar estudiante");
        JButton botonEliminar = new JButton("Eliminar estudiante");
        JButton botonActualizar = new JButton("Actualizar lista");
        JButton botonCerrar = new JButton("Cerrar");

        botonRegistrar.addActionListener(e -> registrarEstudiante());
        botonEditar.addActionListener(e -> editarEstudiante());
        botonEliminar.addActionListener(e -> eliminarEstudiante());
        botonActualizar.addActionListener(e -> cargarEstudiantes());
        botonCerrar.addActionListener(e -> dispose());

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBotones.add(botonRegistrar);
        panelBotones.add(botonEditar);
        panelBotones.add(botonEliminar);
        panelBotones.add(botonActualizar);
        panelBotones.add(botonCerrar);

        JLabel titulo = new JLabel(
                "ESTUDIANTES REGISTRADOS",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 5));

        add(titulo, BorderLayout.NORTH);
        add(new JScrollPane(tablaEstudiantes), BorderLayout.CENTER);
        add(panelBotones, BorderLayout.SOUTH);

        cargarEstudiantes();
    }

    private void registrarEstudiante() {
        JTextField campoNombre = new JTextField();
        JTextField campoRut = new JTextField();
        JTextField campoCurso = new JTextField();
        JTextField campoCorreo = new JTextField();

        JPanel formulario = crearFormulario(
                campoNombre, campoRut, campoCurso, campoCorreo
        );

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Registrar estudiante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = campoNombre.getText().trim();
        String rut = campoRut.getText().trim();
        String curso = campoCurso.getText().trim();
        String correo = campoCorreo.getText().trim();

        if (nombre.isEmpty() || rut.isEmpty()
                || curso.isEmpty() || correo.isEmpty()) {
            mostrarAviso("Completa todos los campos.");
            return;
        }

        Estudiante estudiante = new Estudiante(
                0, nombre, rut, curso, correo
        );

        if (estudianteDAO.registrarEstudiante(estudiante)) {
            JOptionPane.showMessageDialog(
                    this, "Estudiante registrado correctamente."
            );
            cargarEstudiantes();
        } else {
            mostrarError(
                    "No se pudo registrar el estudiante. Comprueba que el RUT no esté repetido."
            );
        }
    }

    private void editarEstudiante() {
        int filaSeleccionada = tablaEstudiantes.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona un estudiante para editarlo.");
            return;
        }

        int filaModelo = tablaEstudiantes.convertRowIndexToModel(
                filaSeleccionada
        );

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        JTextField campoNombre = new JTextField(
                modeloTabla.getValueAt(filaModelo, 1).toString()
        );
        JTextField campoRut = new JTextField(
                modeloTabla.getValueAt(filaModelo, 2).toString()
        );
        JTextField campoCurso = new JTextField(
                modeloTabla.getValueAt(filaModelo, 3).toString()
        );
        JTextField campoCorreo = new JTextField(
                modeloTabla.getValueAt(filaModelo, 4).toString()
        );

        JPanel formulario = crearFormulario(
                campoNombre, campoRut, campoCurso, campoCorreo
        );

        int opcion = JOptionPane.showConfirmDialog(
                this, formulario, "Editar estudiante #" + id,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = campoNombre.getText().trim();
        String rut = campoRut.getText().trim();
        String curso = campoCurso.getText().trim();
        String correo = campoCorreo.getText().trim();

        if (nombre.isEmpty() || rut.isEmpty()
                || curso.isEmpty() || correo.isEmpty()) {
            mostrarAviso("Completa todos los campos.");
            return;
        }

        Estudiante estudiante = new Estudiante(
                id, nombre, rut, curso, correo
        );

        if (estudianteDAO.actualizarEstudiante(estudiante)) {
            JOptionPane.showMessageDialog(
                    this, "Estudiante actualizado correctamente."
            );
            cargarEstudiantes();
        } else {
            mostrarError(
                    "No se pudo actualizar el estudiante. Comprueba que el RUT no esté repetido."
            );
        }
    }

    private void eliminarEstudiante() {
        int filaSeleccionada = tablaEstudiantes.getSelectedRow();

        if (filaSeleccionada == -1) {
            mostrarAviso("Selecciona un estudiante para eliminarlo.");
            return;
        }

        int filaModelo = tablaEstudiantes.convertRowIndexToModel(
                filaSeleccionada
        );

        int id = Integer.parseInt(
                modeloTabla.getValueAt(filaModelo, 0).toString()
        );

        String nombre = modeloTabla.getValueAt(
                filaModelo, 1
        ).toString();

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar al estudiante \"" + nombre + "\"?\n"
                        + "No se podrá eliminar si tiene préstamos asociados.",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        if (estudianteDAO.eliminarEstudiante(id)) {
            JOptionPane.showMessageDialog(
                    this, "Estudiante eliminado correctamente."
            );
            cargarEstudiantes();
        } else {
            mostrarError(
                    "No se pudo eliminar al estudiante. Puede tener préstamos asociados."
            );
        }
    }

    private JPanel crearFormulario(
            JTextField campoNombre,
            JTextField campoRut,
            JTextField campoCurso,
            JTextField campoCorreo
    ) {
        JPanel formulario = new JPanel(new GridLayout(4, 2, 8, 8));

        formulario.add(new JLabel("Nombre completo:"));
        formulario.add(campoNombre);

        formulario.add(new JLabel("RUT:"));
        formulario.add(campoRut);

        formulario.add(new JLabel("Curso:"));
        formulario.add(campoCurso);

        formulario.add(new JLabel("Correo:"));
        formulario.add(campoCorreo);

        return formulario;
    }

    private void cargarEstudiantes() {
        modeloTabla.setRowCount(0);

        List<Estudiante> estudiantes =
                estudianteDAO.listarEstudiantes();

        for (Estudiante estudiante : estudiantes) {
            modeloTabla.addRow(new Object[]{
                    estudiante.getId(),
                    estudiante.getNombre(),
                    estudiante.getRut(),
                    estudiante.getCurso(),
                    estudiante.getCorreo()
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
