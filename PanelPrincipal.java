package view;

import model.*;
import service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelPrincipal extends JFrame {
    
    private Usuario usuarioActual;
    private ClienteService clienteService;
   private UsuarioService usuarioService;
    private ServicioService servicioService;
    
    // Componentes principales
    private JTabbedPane tabbedPane;
    
    // PESTAÑA CLIENTES
    private JPanel panelClientes;
    private JTable tableClientes;
    private DefaultTableModel modeloTablaClientes;
    private CardLayout cardLayoutClientes;
    private JPanel panelContenidoClientes;
    private JPanel panelTablaClientes;
    private JPanel panelFormularioClientes;
    
    // Campos de búsqueda de clientes
    private JTextField txtBuscarNombre, txtBuscarApellido, txtBuscarDniRuc;
    private JComboBox<String> cmbFiltroTipo;
    
    // Campos formulario clientes
    private JTextField txtUsername, txtPassword;
    private JComboBox<String> cmbTipoPersona;
    private JPanel panelDatosPersona;
    private CardLayout cardLayoutPersona;
    private JTextField txtNombres, txtApellidos, txtDni, txtDireccionNat;
    private JTextField txtRazonSocial, txtRuc, txtDireccionJur;
    
    // PESTAÑA SERVICIOS
    private JPanel panelServicios;
    private JTable tableServicios;
    private DefaultTableModel modeloTablaServicios;
    private CardLayout cardLayoutServicios;
    private JPanel panelContenidoServicios;
    private JPanel panelTablaServicios;
    private JPanel panelFormularioServicios;
    
    // Campos de búsqueda de servicios
    private JComboBox<String> cmbFiltroTipoServicio;
    
    // Campos formulario servicios
    private JComboBox<String> cmbTipoServicio;
    private JComboBox<String> cmbModalidad;
    private JTextField txtTarifa, txtFecha, txtHora;
    
    public PanelPrincipal(Usuario usuario) {
        this.usuarioActual = usuario;
        this.clienteService = new ClienteService();
        this.usuarioService = new UsuarioService();
        this.servicioService = new ServicioService();
        
        setTitle("Sistema de Gestión - " + usuario.getRol());
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
        cargarClientes();
        
        // Cargar servicios solo si es ADMIN
        if ("ADMIN".equals(usuario.getRol())) {
            cargarServicios();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Panel superior
        mainPanel.add(crearPanelSuperior(), BorderLayout.NORTH);
        
        // TabbedPane principal
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 13));
        
        // Crear pestaña de clientes (todos los roles)
        crearPestanaClientes();
        tabbedPane.addTab("Gestión de Clientes", panelClientes);
        
        // Crear pestaña de servicios (solo ADMIN)
        if ("ADMIN".equals(usuarioActual.getRol())) {
            crearPestanaServicios();
            tabbedPane.addTab("Gestión de Servicios", panelServicios);
        }
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout());
        
        String nombreUsuario = "";
        String tipoUsuario = usuarioActual.getRol();
        
        if (usuarioActual.getPersona() != null) {
            if (usuarioActual.getPersona() instanceof PersonaJuridica) {
                nombreUsuario = ((PersonaJuridica) usuarioActual.getPersona()).getRazonSocial();
            } else if (usuarioActual.getPersona() instanceof PersonaNatural) {
                PersonaNatural pn = (PersonaNatural) usuarioActual.getPersona();
                nombreUsuario = pn.getNombres() + " " + pn.getApellidos();
            }
        }
        
        JLabel lblBienvenida = new JLabel("Bienvenido " + tipoUsuario + ": " + nombreUsuario);
        lblBienvenida.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(lblBienvenida, BorderLayout.WEST);
        
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        panel.add(btnCerrarSesion, BorderLayout.EAST);
        
        return panel;
    }
    
    // ==================== PESTAÑA CLIENTES ====================
    
    private void crearPestanaClientes() {
        panelClientes = new JPanel(new BorderLayout());
        
        cardLayoutClientes = new CardLayout();
        panelContenidoClientes = new JPanel(cardLayoutClientes);
        
        panelTablaClientes = crearPanelTablaClientes();
        panelFormularioClientes = crearPanelFormularioClientes();
        
        panelContenidoClientes.add(panelTablaClientes, "TABLA");
        panelContenidoClientes.add(panelFormularioClientes, "FORMULARIO");
        
        panelClientes.add(panelContenidoClientes, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelTablaClientes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Lista de Clientes Registrados"));
        
        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new GridBagLayout());
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Búsqueda y Filtros"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Primera fila
        gbc.gridx = 0; gbc.gridy = 0;
        panelBusqueda.add(new JLabel("Nombre:"), gbc);
        
        gbc.gridx = 1;
        txtBuscarNombre = new JTextField(15);
        panelBusqueda.add(txtBuscarNombre, gbc);
        
        gbc.gridx = 2;
        panelBusqueda.add(new JLabel("Apellido:"), gbc);
        
        gbc.gridx = 3;
        txtBuscarApellido = new JTextField(15);
        panelBusqueda.add(txtBuscarApellido, gbc);
        
        // Segunda fila
        gbc.gridx = 0; gbc.gridy = 1;
        panelBusqueda.add(new JLabel("DNI/RUC:"), gbc);
        
        gbc.gridx = 1;
        txtBuscarDniRuc = new JTextField(15);
        panelBusqueda.add(txtBuscarDniRuc, gbc);
        
        gbc.gridx = 2;
        panelBusqueda.add(new JLabel("Tipo Cliente:"), gbc);
        
        gbc.gridx = 3;
        cmbFiltroTipo = new JComboBox<>(new String[]{"Todos", "Natural", "Jurídica"});
        // Habilitar solo para ADMIN
        cmbFiltroTipo.setEnabled("ADMIN".equals(usuarioActual.getRol()));
        panelBusqueda.add(cmbFiltroTipo, gbc);
        
        // Tercera fila - Botones
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        
        JPanel panelBotonesBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.setPreferredSize(new Dimension(120, 30));
        btnBuscar.addActionListener(e -> buscarClientes());
        
        JButton btnResetear = new JButton("Resetear Búsqueda");
        btnResetear.setPreferredSize(new Dimension(150, 30));
        btnResetear.addActionListener(e -> resetearBusqueda());
        
        panelBotonesBusqueda.add(btnBuscar);
        panelBotonesBusqueda.add(btnResetear);
        
        panelBusqueda.add(panelBotonesBusqueda, gbc);
        
        panel.add(panelBusqueda, BorderLayout.NORTH);
        
        // Tabla
        String[] columnas = {"ID", "Usuario", "Tipo", "Nombres", "Apellidos", "DNI/RUC", "Dirección"};
        modeloTablaClientes = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableClientes = new JTable(modeloTablaClientes);
        tableClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableClientes.getTableHeader().setReorderingAllowed(false);
        tableClientes.setRowHeight(25);
        tableClientes.setFont(new Font("Arial", Font.PLAIN, 12));
        tableClientes.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(tableClientes);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnVerDetalle = new JButton("Ver Detalle");
        btnVerDetalle.setPreferredSize(new Dimension(140, 35));
        btnVerDetalle.addActionListener(e -> verDetalleCliente());
        
        JButton btnRegistrarCliente = new JButton("Registrar Cliente");
        btnRegistrarCliente.setPreferredSize(new Dimension(140, 35));
        btnRegistrarCliente.addActionListener(e -> mostrarFormularioCliente());
        
        panelBotones.add(btnVerDetalle);
        panelBotones.add(btnRegistrarCliente);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelFormularioClientes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Registro de Nuevo Cliente"));
        
        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        txtUsername = new JTextField(25);
        panelForm.add(txtUsername, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        txtPassword = new JPasswordField(25);
        panelForm.add(txtPassword, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Tipo de Persona:"), gbc);
        gbc.gridx = 1;
        cmbTipoPersona = new JComboBox<>(new String[]{"Natural", "Jurídica"});
        cmbTipoPersona.addActionListener(e -> cambiarTipoPersona());
        panelForm.add(cmbTipoPersona, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        cardLayoutPersona = new CardLayout();
        panelDatosPersona = new JPanel(cardLayoutPersona);
        panelDatosPersona.add(crearPanelPersonaNatural(), "NATURAL");
        panelDatosPersona.add(crearPanelPersonaJuridica(), "JURIDICA");
        panelForm.add(panelDatosPersona, gbc);
        
        JScrollPane scrollForm = new JScrollPane(panelForm);
        scrollForm.setBorder(null);
        panel.add(scrollForm, BorderLayout.CENTER);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnGuardar = new JButton("Guardar Cliente");
        btnGuardar.setPreferredSize(new Dimension(140, 35));
        btnGuardar.addActionListener(e -> guardarCliente());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setPreferredSize(new Dimension(140, 35));
        btnCancelar.addActionListener(e -> cancelarRegistroCliente());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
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
        txtNombres = new JTextField(25);
        panel.add(txtNombres, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Apellidos:"), gbc);
        gbc.gridx = 1;
        txtApellidos = new JTextField(25);
        panel.add(txtApellidos, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("DNI:"), gbc);
        gbc.gridx = 1;
        txtDni = new JTextField(25);
        panel.add(txtDni, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccionNat = new JTextField(25);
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
        txtRazonSocial = new JTextField(25);
        panel.add(txtRazonSocial, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("RUC:"), gbc);
        gbc.gridx = 1;
        txtRuc = new JTextField(25);
        panel.add(txtRuc, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccionJur = new JTextField(25);
        panel.add(txtDireccionJur, gbc);
        
        return panel;
    }
    
    // ==================== PESTAÑA SERVICIOS ====================
    
    private void crearPestanaServicios() {
        panelServicios = new JPanel(new BorderLayout());
        
        cardLayoutServicios = new CardLayout();
        panelContenidoServicios = new JPanel(cardLayoutServicios);
        
        panelTablaServicios = crearPanelTablaServicios();
        panelFormularioServicios = crearPanelFormularioServicios();
        
        panelContenidoServicios.add(panelTablaServicios, "TABLA");
        panelContenidoServicios.add(panelFormularioServicios, "FORMULARIO");
        
        panelServicios.add(panelContenidoServicios, BorderLayout.CENTER);
    }
    
    private JPanel crearPanelTablaServicios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Lista de Servicios Registrados"));
        
        // Panel de búsqueda
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Filtro de Búsqueda"));
        
        panelBusqueda.add(new JLabel("Tipo de Servicio:"));
        
        cmbFiltroTipoServicio = new JComboBox<>(new String[]{"Todos", "ALMACENAMIENTO", "DISTRIBUCION", "TRANSPORTE"});
        cmbFiltroTipoServicio.setPreferredSize(new Dimension(180, 25));
        panelBusqueda.add(cmbFiltroTipoServicio);
        
        JButton btnBuscarServicio = new JButton("Buscar");
        btnBuscarServicio.setPreferredSize(new Dimension(100, 30));
        btnBuscarServicio.addActionListener(e -> buscarServicios());
        panelBusqueda.add(btnBuscarServicio);
        
        JButton btnResetearServicio = new JButton("Resetear");
        btnResetearServicio.setPreferredSize(new Dimension(100, 30));
        btnResetearServicio.addActionListener(e -> resetearBusquedaServicios());
        panelBusqueda.add(btnResetearServicio);
        
        panel.add(panelBusqueda, BorderLayout.NORTH);
        
        // Tabla
        String[] columnas = {"ID", "Tipo de Servicio", "Modalidad", "Tarifa", "Fecha", "Hora"};
        modeloTablaServicios = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableServicios = new JTable(modeloTablaServicios);
        tableServicios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableServicios.getTableHeader().setReorderingAllowed(false);
        tableServicios.setRowHeight(25);
        tableServicios.setFont(new Font("Arial", Font.PLAIN, 12));
        tableServicios.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        JScrollPane scrollPane = new JScrollPane(tableServicios);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnVerDetalle = new JButton("Ver Detalle");
        btnVerDetalle.setPreferredSize(new Dimension(140, 35));
        btnVerDetalle.addActionListener(e -> verDetalleServicio());
        
        JButton btnRegistrarServicio = new JButton("Registrar Servicio");
        btnRegistrarServicio.setPreferredSize(new Dimension(140, 35));
        btnRegistrarServicio.addActionListener(e -> mostrarFormularioServicio());
        
        panelBotones.add(btnVerDetalle);
        panelBotones.add(btnRegistrarServicio);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel crearPanelFormularioServicios() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Registro de Nuevo Servicio"));
        
        JPanel panelForm = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        int row = 0;
        
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Tipo de Servicio:"), gbc);
        gbc.gridx = 1;
        cmbTipoServicio = new JComboBox<>(new String[]{"ALMACENAMIENTO", "DISTRIBUCION", "TRANSPORTE"});
        cmbTipoServicio.setPreferredSize(new Dimension(250, 25));
        cmbTipoServicio.addActionListener(e -> actualizarModalidades());
        panelForm.add(cmbTipoServicio, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Modalidad:"), gbc);
        gbc.gridx = 1;
        cmbModalidad = new JComboBox<>();
        cmbModalidad.setPreferredSize(new Dimension(250, 25));
        panelForm.add(cmbModalidad, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Tarifa (S/):"), gbc);
        gbc.gridx = 1;
        txtTarifa = new JTextField(25);
        panelForm.add(txtTarifa, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Fecha (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        txtFecha = new JTextField(25);
        panelForm.add(txtFecha, gbc);
        
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        panelForm.add(new JLabel("Hora (HH:MM):"), gbc);
        gbc.gridx = 1;
        txtHora = new JTextField(25);
        panelForm.add(txtHora, gbc);
        
        // Instrucciones
        row++;
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        JLabel lblInstruccion = new JLabel("<html><i>Ejemplo: Fecha: 2025-11-23, Hora: 14:30</i></html>");
        lblInstruccion.setForeground(new Color(100, 100, 100));
        panelForm.add(lblInstruccion, gbc);
        
        // Inicializar modalidades
        actualizarModalidades();
        
        panel.add(panelForm, BorderLayout.CENTER);
        
        // Botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        JButton btnGuardar = new JButton("Guardar Servicio");
        btnGuardar.setPreferredSize(new Dimension(140, 35));
        btnGuardar.addActionListener(e -> guardarServicio());
        
        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setPreferredSize(new Dimension(140, 35));
        btnCancelar.addActionListener(e -> cancelarRegistroServicio());
        
        panelBotones.add(btnGuardar);
        panelBotones.add(btnCancelar);
        
        panel.add(panelBotones, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // ==================== MÉTODOS DE CLIENTES ====================
    
    private void cargarClientes() {
        modeloTablaClientes.setRowCount(0);
        
        try {
            List<Cliente> clientes = clienteService.listarClientes();
            mostrarClientesEnTabla(clientes);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar clientes: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarClientesEnTabla(List<Cliente> clientes) {
        modeloTablaClientes.setRowCount(0);
        
        for (Cliente c : clientes) {
            Object[] fila = new Object[7];
            fila[0] = c.getId();
            fila[1] = c.getUsuario().getUsername();
            
            if (c.getUsuario().getPersona() instanceof PersonaNatural) {
                PersonaNatural pn = (PersonaNatural) c.getUsuario().getPersona();
                fila[2] = "Natural";
                fila[3] = pn.getNombres();
                fila[4] = pn.getApellidos();
                fila[5] = pn.getDni();
                fila[6] = pn.getDireccion();
            } else if (c.getUsuario().getPersona() instanceof PersonaJuridica) {
                PersonaJuridica pj = (PersonaJuridica) c.getUsuario().getPersona();
                fila[2] = "Jurídica";
                fila[3] = pj.getRazonSocial();
                fila[4] = "-";
                fila[5] = pj.getRuc();
                fila[6] = pj.getDireccion();
            }
            
            modeloTablaClientes.addRow(fila);
        }
    }
    
    private void buscarClientes() {
        try {
            String nombre = txtBuscarNombre.getText().trim().toLowerCase();
            String apellido = txtBuscarApellido.getText().trim().toLowerCase();
            String dniRuc = txtBuscarDniRuc.getText().trim().toLowerCase();
            String tipoFiltro = (String) cmbFiltroTipo.getSelectedItem();
            
            List<Cliente> clientes = clienteService.listarClientes();
            List<Cliente> clientesFiltrados = new ArrayList<>();
            
            for (Cliente c : clientes) {
                boolean cumpleFiltro = true;
                
                // Filtro por tipo (solo para ADMIN)
                if ("ADMIN".equals(usuarioActual.getRol()) && !"Todos".equals(tipoFiltro)) {
                    if (c.getUsuario().getPersona() instanceof PersonaNatural && !"Natural".equals(tipoFiltro)) {
                        cumpleFiltro = false;
                    } else if (c.getUsuario().getPersona() instanceof PersonaJuridica && !"Jurídica".equals(tipoFiltro)) {
                        cumpleFiltro = false;
                    }
                }
                
                if (!cumpleFiltro) continue;
                
                // Filtros por campos de texto
                if (c.getUsuario().getPersona() instanceof PersonaNatural) {
                    PersonaNatural pn = (PersonaNatural) c.getUsuario().getPersona();
                    
                    if (!nombre.isEmpty() && (pn.getNombres() == null || !pn.getNombres().toLowerCase().contains(nombre))) {
                        cumpleFiltro = false;
                    }
                    
                    if (!apellido.isEmpty() && (pn.getApellidos() == null || !pn.getApellidos().toLowerCase().contains(apellido))) {
                        cumpleFiltro = false;
                    }
                    
                    if (!dniRuc.isEmpty() && (pn.getDni() == null || !pn.getDni().toLowerCase().contains(dniRuc))) {
                        cumpleFiltro = false;
                    }
                    
                } else if (c.getUsuario().getPersona() instanceof PersonaJuridica) {
                    PersonaJuridica pj = (PersonaJuridica) c.getUsuario().getPersona();
                    
                    // Para jurídica, el nombre busca en razón social
                    if (!nombre.isEmpty() && (pj.getRazonSocial() == null || !pj.getRazonSocial().toLowerCase().contains(nombre))) {
                        cumpleFiltro = false;
                    }
                    
                    // Apellido no aplica para jurídica
                    if (!apellido.isEmpty()) {
                        cumpleFiltro = false;
                    }
                    
                    if (!dniRuc.isEmpty() && (pj.getRuc() == null || !pj.getRuc().toLowerCase().contains(dniRuc))) {
                        cumpleFiltro = false;
                    }
                }
                
                if (cumpleFiltro) {
                    clientesFiltrados.add(c);
                }
            }
            
            mostrarClientesEnTabla(clientesFiltrados);
            
            if (clientesFiltrados.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No se encontraron clientes con los criterios de búsqueda", 
                    "Sin resultados", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al buscar clientes: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetearBusqueda() {
        txtBuscarNombre.setText("");
        txtBuscarApellido.setText("");
        txtBuscarDniRuc.setText("");
        cmbFiltroTipo.setSelectedIndex(0);
        cargarClientes();
    }
    
    private void verDetalleCliente() {
        int filaSeleccionada = tableClientes.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione un cliente", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int clienteId = (Integer) modeloTablaClientes.getValueAt(filaSeleccionada, 0);
            Cliente cliente = clienteService.obtenerCliente(clienteId);
            
            StringBuilder detalle = new StringBuilder();
            detalle.append("═══════════════════════════════\n");
            detalle.append("    DETALLE DEL CLIENTE\n");
            detalle.append("═══════════════════════════════\n\n");
            detalle.append("ID Cliente: ").append(cliente.getId()).append("\n");
            detalle.append("Usuario: ").append(cliente.getUsuario().getUsername()).append("\n");
            detalle.append("Rol: ").append(cliente.getUsuario().getRol()).append("\n\n");
            
            if (cliente.getUsuario().getPersona() instanceof PersonaNatural) {
                PersonaNatural pn = (PersonaNatural) cliente.getUsuario().getPersona();
                detalle.append("Tipo: Persona Natural\n");
                detalle.append("───────────────────────────────\n");
                detalle.append("Nombres: ").append(pn.getNombres()).append("\n");
                detalle.append("Apellidos: ").append(pn.getApellidos()).append("\n");
                detalle.append("DNI: ").append(pn.getDni()).append("\n");
                detalle.append("Dirección: ").append(pn.getDireccion()).append("\n");
            } else if (cliente.getUsuario().getPersona() instanceof PersonaJuridica) {
                PersonaJuridica pj = (PersonaJuridica) cliente.getUsuario().getPersona();
                detalle.append("Tipo: Persona Jurídica\n");
                detalle.append("───────────────────────────────\n");
                detalle.append("Razón Social: ").append(pj.getRazonSocial()).append("\n");
                detalle.append("RUC: ").append(pj.getRuc()).append("\n");
                detalle.append("Dirección: ").append(pj.getDireccion()).append("\n");
            }
            
            JTextArea textArea = new JTextArea(detalle.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(450, 350));
            
            JOptionPane.showMessageDialog(this, 
                scrollPane, 
                "Detalle del Cliente", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al obtener detalle: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarFormularioCliente() {
        limpiarFormularioCliente();
        cardLayoutClientes.show(panelContenidoClientes, "FORMULARIO");
    }
    
    private void guardarCliente() {
        try {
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
            
            usuarioService.registrarUsuario(usuario);
            
            Cliente cliente = new Cliente();
            cliente.setUsuario(usuario);
            clienteService.registrarCliente(cliente);
            
            JOptionPane.showMessageDialog(this, 
                "Cliente registrado exitosamente", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
            
            cargarClientes();
            cardLayoutClientes.show(panelContenidoClientes, "TABLA");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al registrar cliente: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelarRegistroCliente() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Desea cancelar el registro?", 
            "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            cardLayoutClientes.show(panelContenidoClientes, "TABLA");
        }
    }
    
    private void limpiarFormularioCliente() {
        txtUsername.setText("");
        txtPassword.setText("");
        cmbTipoPersona.setSelectedIndex(0);
        txtNombres.setText("");
        txtApellidos.setText("");
        txtDni.setText("");
        txtDireccionNat.setText("");
        txtRazonSocial.setText("");
        txtRuc.setText("");
        txtDireccionJur.setText("");
        cardLayoutPersona.show(panelDatosPersona, "NATURAL");
    }
    
    private void cambiarTipoPersona() {
        String tipo = (String) cmbTipoPersona.getSelectedItem();
        if ("Natural".equals(tipo)) {
            cardLayoutPersona.show(panelDatosPersona, "NATURAL");
        } else {
            cardLayoutPersona.show(panelDatosPersona, "JURIDICA");
        }
    }
    
    // ==================== MÉTODOS DE SERVICIOS ====================
    
    private void cargarServicios() {
        modeloTablaServicios.setRowCount(0);
        
        try {
            List<Servicio> servicios = servicioService.listarServicios();
            mostrarServiciosEnTabla(servicios);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al cargar servicios: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarServiciosEnTabla(List<Servicio> servicios) {
        modeloTablaServicios.setRowCount(0);
        
        for (Servicio s : servicios) {
            Object[] fila = new Object[6];
            fila[0] = s.getId();
            fila[1] = s.getTipoServicio();
            fila[2] = s.getModalidad();
            fila[3] = String.format("S/ %.2f", s.getTarifa());
            fila[4] = s.getFecha();
            fila[5] = s.getHora();
            
            modeloTablaServicios.addRow(fila);
        }
    }
    
    private void buscarServicios() {
        try {
            String tipoFiltro = (String) cmbFiltroTipoServicio.getSelectedItem();
            
            List<Servicio> servicios = servicioService.listarServicios();
            
            if ("Todos".equals(tipoFiltro)) {
                mostrarServiciosEnTabla(servicios);
            } else {
                List<Servicio> serviciosFiltrados = new ArrayList<>();
                
                for (Servicio s : servicios) {
                    if (s.getTipoServicio().equals(tipoFiltro)) {
                        serviciosFiltrados.add(s);
                    }
                }
                
                mostrarServiciosEnTabla(serviciosFiltrados);
                
                if (serviciosFiltrados.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "No se encontraron servicios del tipo: " + tipoFiltro, 
                        "Sin resultados", 
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al buscar servicios: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resetearBusquedaServicios() {
        cmbFiltroTipoServicio.setSelectedIndex(0);
        cargarServicios();
    }
    
    private void verDetalleServicio() {
        int filaSeleccionada = tableServicios.getSelectedRow();
        
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, 
                "Seleccione un servicio", 
                "Advertencia", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int servicioId = (Integer) modeloTablaServicios.getValueAt(filaSeleccionada, 0);
            Servicio servicio = servicioService.obtenerServicio(servicioId);
            
            StringBuilder detalle = new StringBuilder();
            detalle.append("═══════════════════════════════\n");
            detalle.append("    DETALLE DEL SERVICIO\n");
            detalle.append("═══════════════════════════════\n\n");
            detalle.append("ID Servicio: ").append(servicio.getId()).append("\n");
            detalle.append("Tipo: ").append(servicio.getTipoServicio()).append("\n");
            detalle.append("Modalidad: ").append(servicio.getModalidad()).append("\n");
            detalle.append("Tarifa: S/ ").append(String.format("%.2f", servicio.getTarifa())).append("\n");
            detalle.append("Fecha: ").append(servicio.getFecha()).append("\n");
            detalle.append("Hora: ").append(servicio.getHora()).append("\n");
            
            JTextArea textArea = new JTextArea(detalle.toString());
            textArea.setEditable(false);
            textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setPreferredSize(new Dimension(400, 250));
            
            JOptionPane.showMessageDialog(this, 
                scrollPane, 
                "Detalle del Servicio", 
                JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al obtener detalle: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void mostrarFormularioServicio() {
        limpiarFormularioServicio();
        actualizarModalidades(); // Asegurar que las modalidades estén correctas
        cardLayoutServicios.show(panelContenidoServicios, "FORMULARIO");
    }
    
    private void actualizarModalidades() {
        String tipoServicio = (String) cmbTipoServicio.getSelectedItem();
        cmbModalidad.removeAllItems();
        
        switch (tipoServicio) {
            case "ALMACENAMIENTO":
                cmbModalidad.addItem("Intemperie");
                cmbModalidad.addItem("Techado");
                cmbModalidad.addItem("Cámaras");
                cmbModalidad.addItem("Silos graneleros");
                cmbModalidad.addItem("Materiales peligrosos");
                break;
                
            case "DISTRIBUCION":
                cmbModalidad.addItem("Seco");
                cmbModalidad.addItem("Líquido");
                cmbModalidad.addItem("Refrigerado");
                break;
                
            case "TRANSPORTE":
                cmbModalidad.addItem("Terrestre");
                cmbModalidad.addItem("Fluvial");
                cmbModalidad.addItem("Aéreo");
                cmbModalidad.addItem("Multimodal");
                break;
        }
    }
    
    private void guardarServicio() {
        try {
            // Validar campos
            if (cmbModalidad.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, 
                    "Seleccione una modalidad del servicio", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (txtTarifa.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese la tarifa del servicio", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (txtFecha.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese la fecha del servicio", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (txtHora.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese la hora del servicio", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Validar tarifa numérica
            double tarifa;
            try {
                tarifa = Double.parseDouble(txtTarifa.getText().trim());
                if (tarifa <= 0) {
                    JOptionPane.showMessageDialog(this, 
                        "La tarifa debe ser mayor a cero", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, 
                    "Ingrese una tarifa válida (número)", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String tipoServicio = (String) cmbTipoServicio.getSelectedItem();
            String modalidad = (String) cmbModalidad.getSelectedItem();
            String fecha = txtFecha.getText().trim();
            String hora = txtHora.getText().trim();
            
            // Crear el servicio según el tipo
            Servicio servicio;
            switch (tipoServicio) {
                case "ALMACENAMIENTO":
                    servicio = new Almacenamiento(modalidad, tarifa, fecha, hora);
                    break;
                case "DISTRIBUCION":
                    servicio = new Distribucion(modalidad, tarifa, fecha, hora);
                    break;
                case "TRANSPORTE":
                    servicio = new Transporte(modalidad, tarifa, fecha, hora);
                    break;
                default:
                    throw new Exception("Tipo de servicio no válido");
            }
            
            servicioService.registrarServicio(servicio);
            
            JOptionPane.showMessageDialog(this, 
                "Servicio registrado exitosamente", 
                "Éxito", 
                JOptionPane.INFORMATION_MESSAGE);
            
            cargarServicios();
            cardLayoutServicios.show(panelContenidoServicios, "TABLA");
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Error al registrar servicio: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void cancelarRegistroServicio() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Desea cancelar el registro?", 
            "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            cardLayoutServicios.show(panelContenidoServicios, "TABLA");
        }
    }
    
    private void limpiarFormularioServicio() {
        cmbTipoServicio.setSelectedIndex(0);
        actualizarModalidades();
        txtTarifa.setText("");
        txtFecha.setText("");
        txtHora.setText("");
    }
    
    // ==================== MÉTODOS COMUNES ====================
    
    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "¿Está seguro que desea cerrar sesión?", 
            "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}