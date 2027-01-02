package vista;

import javax.swing.*;
import java.awt.*;

public class VentanaBibliotecario extends JFrame {

    public VentanaBibliotecario(String nombreUsuario) {
        setTitle("Biblioteca Escolar - Panel del Bibliotecario");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(10, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titulo = new JLabel(
                "BIBLIOTECA ESCOLAR",
                SwingConstants.CENTER
        );
        titulo.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel bienvenida = new JLabel(
                "Bienvenido/a, " + nombreUsuario,
                SwingConstants.CENTER
        );
        bienvenida.setFont(new Font("Arial", Font.PLAIN, 16));

        JPanel encabezado = new JPanel(new GridLayout(2, 1, 5, 5));
        encabezado.add(titulo);
        encabezado.add(bienvenida);

        JPanel botones = new JPanel(new GridLayout(4, 1, 10, 10));

        JButton botonLibros = new JButton("Administrar libros");
        JButton botonEstudiantes = new JButton("Administrar estudiantes");
        JButton botonCategorias = new JButton("Administrar categorías");
        JButton botonPrestamos = new JButton(
                "Gestionar préstamos y devoluciones"
        );

        botones.add(botonLibros);
        botones.add(botonEstudiantes);
        botones.add(botonCategorias);
        botones.add(botonPrestamos);

        JLabel estado = new JLabel(
                "Selecciona una opción para continuar.",
                SwingConstants.CENTER
        );

        botonLibros.addActionListener(e -> {
            VentanaLibros ventana = new VentanaLibros();
            ventana.setVisible(true);
        });

        botonEstudiantes.addActionListener(e -> {
            VentanaEstudiantes ventana = new VentanaEstudiantes();
            ventana.setVisible(true);
        });

        botonCategorias.addActionListener(e -> {
            VentanaCategorias ventana = new VentanaCategorias();
            ventana.setVisible(true);
        });

        botonPrestamos.addActionListener(e -> {
            VentanaPrestamos ventana = new VentanaPrestamos();
            ventana.setVisible(true);
        });

        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(botones, BorderLayout.CENTER);
        panel.add(estado, BorderLayout.SOUTH);

        add(panel);
    }
}
