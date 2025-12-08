/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import model.Usuario;
import model.Cliente;


import javax.swing.*;
import java.awt.*;
import model.PersonaJuridica;
import model.PersonaNatural;
import service.ClienteService;
import service.UsuarioService;

public class RegistroFrame extends JFrame {
    
    private JTextField txtUsername, txtPassword;
    private JComboBox<String> cmbTipoPersona;
    private JPanel panelDatosPersona;
    private CardLayout cardLayout;
    
    // Campos PersonaNatural
    private JTextField txtNombres, txtApellidos, txtDni, txtDireccionNat;
    
    // Campos PersonaJuridica
    private JTextField txtRazonSocial, txtRuc, txtDireccionJur;
    
    public RegistroFrame() {
        setTitle("Registro de Usuario");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Título
        JLabel lblTitulo = new JLabel("Registro de Nuevo Usuario", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(lblTitulo, BorderLayout.NORTH);
        
        // Panel central con formulario
        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        // Usuario
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(20);
        panelForm.add(txtUsername, gbc);
        
        // Contraseña
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(20);
        panelForm.add(txtPassword, gbc);
        
        // Tipo de persona
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Tipo de Persona:"), gbc);
        gbc.gridx = 1;
        cmbTipoPersona = new JComboBox<>(new String[]{"Natural", "Jurídica"});
        cmbTipoPersona.addActionListener(e -> cambiarTipoPersona());
        panelForm.add(cmbTipoPersona, gbc);
        
        // Panel con CardLayout para datos de persona
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        cardLayout = new CardLayout();
        panelDatosPersona = new JPanel(cardLayout);
        panelDatosPersona.add(crearPanelPersonaNatural(), "NATURAL");
        panelDatosPersona.add(crearPanelPersonaJuridica(), "JURIDICA");
        panelForm.add(panelDatosPersona, gbc);
        
        mainPanel.add(panelForm, BorderLayout.CENTER);
        
        // Panel de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        
        JButton btnRegistrar = new JButton("Registrar");
        btnRegistrar.addActionListener(e -> registrar());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.addActionListener(e -> cancelar());
        
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnCancelar);
        
        mainPanel.add(panelBotones, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel crearPanelPersonaNatural() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos Personales"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Nombres:"), gbc);
        gbc.gridx = 1;
        txtNombres = new JTextField(20);
        panel.add(txtNombres, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Apellidos:"), gbc);
        gbc.gridx = 1;
        txtApellidos = new JTextField(20);
        panel.add(txtApellidos, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("DNI:"), gbc);
        gbc.gridx = 1;
        txtDni = new JTextField(20);
        panel.add(txtDni, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccionNat = new JTextField(20);
        panel.add(txtDireccionNat, gbc);
        
        return panel;
    }
    
    private JPanel crearPanelPersonaJuridica() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Datos de Empresa"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Razón Social:"), gbc);
        gbc.gridx = 1;
        txtRazonSocial = new JTextField(20);
        panel.add(txtRazonSocial, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("RUC:"), gbc);
        gbc.gridx = 1;
        txtRuc = new JTextField(20);
        panel.add(txtRuc, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccionJur = new JTextField(20);
        panel.add(txtDireccionJur, gbc);
        
        return panel;
    }
    
    private void cambiarTipoPersona() {
        String tipo = (String) cmbTipoPersona.getSelectedItem();
        if ("Natural".equals(tipo)) {
            cardLayout.show(panelDatosPersona, "NATURAL");
        } else {
            cardLayout.show(panelDatosPersona, "JURIDICA");
        }
    }
    
    private void registrar() {
        try {
            // Validar campos básicos
            if (txtUsername.getText().trim().isEmpty() || txtPassword.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Complete usuario y contraseña", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Usuario usuario = new Usuario();
            usuario.setUsername(txtUsername.getText().trim());
            usuario.setPassword(txtPassword.getText().trim());
            usuario.setRol("CLIENTE");
            
            String tipoPersona = (String) cmbTipoPersona.getSelectedItem();
            
            if ("Natural".equals(tipoPersona)) {
                if (txtNombres.getText().trim().isEmpty() || txtDni.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Complete nombres y DNI", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                PersonaNatural pn = new PersonaNatural();
                pn.setNombres(txtNombres.getText().trim());
                pn.setApellidos(txtApellidos.getText().trim());
                pn.setDni(txtDni.getText().trim());
                pn.setDireccion(txtDireccionNat.getText().trim());
                usuario.setPersona(pn);
                
            } else {
                if (txtRazonSocial.getText().trim().isEmpty() || txtRuc.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Complete razón social y RUC", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                PersonaJuridica pj = new PersonaJuridica();
                pj.setRazonSocial(txtRazonSocial.getText().trim());
                pj.setRuc(txtRuc.getText().trim());
                pj.setDireccion(txtDireccionJur.getText().trim());
                usuario.setPersona(pj);
            }
            
            // Registrar usuario
            UsuarioService usuarioService = new UsuarioService();
            usuarioService.registrarUsuario(usuario);
            
            // Registrar como cliente
            Cliente cliente = new Cliente();
            cliente.setUsuario(usuario);
            ClienteService clienteService = new ClienteService();
            clienteService.registrarCliente(cliente);
            
            JOptionPane.showMessageDialog(this, 
                "Usuario registrado exitosamente", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // Volver al login
            new LoginFrame().setVisible(true);
            this.dispose();
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al registrar: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelar() {
        new LoginFrame().setVisible(true);
        this.dispose();
    }
}