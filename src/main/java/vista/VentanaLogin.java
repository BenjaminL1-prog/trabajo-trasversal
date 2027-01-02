package vista;

import dao.UsuarioDAO;
import modelo.Usuario;

import javax.swing.*;
import java.awt.*;

public class VentanaLogin extends JFrame {

    private JTextField campoRut;
    private JPasswordField campoContrasena;
    private JButton botonIngresar;

    public VentanaLogin() {
        setTitle("Biblioteca Escolar - Inicio de sesión");
        setSize(400, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titulo = new JLabel(
                "BIBLIOTECA ESCOLAR",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 20));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titulo, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(new JLabel("RUT:"), gbc);

        campoRut = new JTextField(18);
        gbc.gridx = 1;
        panel.add(campoRut, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(new JLabel("Contraseña:"), gbc);

        campoContrasena = new JPasswordField(18);
        gbc.gridx = 1;
        panel.add(campoContrasena, gbc);

        botonIngresar = new JButton("Ingresar");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(botonIngresar, gbc);

        add(panel);

        botonIngresar.addActionListener(e -> validarLogin());
        campoContrasena.addActionListener(e -> validarLogin());
    }

    private void validarLogin() {
        String rut = campoRut.getText().trim();
        char[] contrasena = campoContrasena.getPassword();
        campoContrasena.setText("");

        if (rut.isEmpty() || contrasena.length == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Ingresa tu RUT y contraseña.",
                    "Campos obligatorios",
                    JOptionPane.WARNING_MESSAGE
            );
            java.util.Arrays.fill(contrasena, '\0');
            return;
        }

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        Usuario usuario;
        try {
            usuario = usuarioDAO.iniciarSesion(rut, contrasena);
        } finally {
            java.util.Arrays.fill(contrasena, '\0');
        }

        if (usuario == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "RUT o contraseña incorrectos.",
                    "Error de inicio de sesión",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        if ("bibliotecario".equalsIgnoreCase(usuario.getRol())) {
            VentanaBibliotecario ventana =
                    new VentanaBibliotecario(usuario.getNombre());
            ventana.setVisible(true);
            dispose();

        } else if ("estudiante".equalsIgnoreCase(usuario.getRol())) {
            VentanaEstudiante ventana =
                    new VentanaEstudiante(usuario.getNombre());
            ventana.setVisible(true);
            dispose();

        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "El rol de esta cuenta no está reconocido.",
                    "Error de acceso",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
