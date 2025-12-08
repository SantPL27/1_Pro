package view;

import javax.swing.*;
import java.awt.*;
import utils.ConexionSQLite;

public class LoginFrame extends JFrame {

    public LoginFrame() {
        // Inicializar base de datos
        
        
        setTitle("Sistema de Gestión - Login");
        setSize(400, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Título
        JLabel lblTitulo = new JLabel("Sistema de Gestión", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(lblTitulo, gbc);
        
        gbc.gridwidth = 1;
        
        // Usuario
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Usuario:"), gbc);
        
        gbc.gridx = 1;
        JTextField txtUsername = new JTextField(15);
        panel.add(txtUsername, gbc);
        
        // Contraseña
        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Contraseña:"), gbc);
        
        gbc.gridx = 1;
        JPasswordField txtPassword = new JPasswordField(15);
        panel.add(txtPassword, gbc);
        
        // Botón
        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        
        JPanel panelBoton = new JPanel(new FlowLayout(FlowLayout.CENTER));
        
        JButton btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setPreferredSize(new Dimension(140, 30));
        btnLogin.addActionListener(e -> login(txtUsername.getText(), 
                                               new String(txtPassword.getPassword())));
        
        panelBoton.add(btnLogin);
        
        panel.add(panelBoton, gbc);
        
        add(panel);
        
        // Enter para login
        txtPassword.addActionListener(e -> btnLogin.doClick());
    }
    
    private void login(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Complete todos los campos", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            service.UsuarioService service = new service.UsuarioService();
            model.Usuario usuario = service.obtenerPorUsername(username);
            
            if (usuario == null) {
                JOptionPane.showMessageDialog(this, 
                    "Usuario no encontrado", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (!usuario.getPassword().equals(password)) {
                JOptionPane.showMessageDialog(this, 
                    "Contraseña incorrecta", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Login exitoso
            new PanelPrincipal(usuario).setVisible(true);
            this.dispose();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al iniciar sesión: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginFrame().setVisible(true);
        });
    }
}