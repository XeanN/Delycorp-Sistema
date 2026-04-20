package view;

import database.Conexion;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginView extends JFrame {

    JTextField txtUsuario;
    JPasswordField txtPassword;

    public LoginView() {

        setTitle("Login - DELYCORP");
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        Color primario = new Color(52, 152, 219);

        // 🔵 TÍTULO
        JLabel titulo = new JLabel("DELYCORP", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(primario);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        add(titulo, BorderLayout.NORTH);

        // 🔹 FORMULARIO
        JPanel panel = new JPanel(new GridLayout(2, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));

        panel.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panel.add(txtUsuario);

        panel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        add(panel, BorderLayout.CENTER);

        // 🔘 BOTÓN LOGIN
        JButton btnLogin = new JButton("Ingresar");
        btnLogin.setBackground(primario);
        btnLogin.setForeground(Color.WHITE);

        JPanel panelBoton = new JPanel();
        panelBoton.add(btnLogin);

        add(panelBoton, BorderLayout.SOUTH);

        // 🔥 EVENTO LOGIN
        btnLogin.addActionListener(e -> login());
    }

    private void login() {

        String usuario = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());

        try (Connection con = Conexion.conectar();
                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM usuarios WHERE usuario=? AND password=?")) {

            ps.setString(1, usuario);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                String rol = rs.getString("rol");

                JOptionPane.showMessageDialog(this, "Bienvenido " + usuario);

                // 🔥 CONTROL POR ROL
                switch (rol) {

                    case "ADMIN":
                        new AdminView().setVisible(true);
                        break;

                    case "VENTAS":
                        new MainView().setVisible(true);
                        break;

                    case "COMPRAS":
                        new CompraView().setVisible(true);
                        break;

                    default:
                        JOptionPane.showMessageDialog(this, "Rol no reconocido");
                        return;
                }

                dispose(); // cerrar login

            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error en login");
        }
    }
}