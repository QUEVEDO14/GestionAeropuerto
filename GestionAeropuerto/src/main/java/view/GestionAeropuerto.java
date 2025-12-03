/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package view;
import controller.SistemaAeropuerto;
import model.Pasajero;
import model.Vuelo;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
/**
 *
 * @author queve
 */

public class GestionAeropuerto extends javax.swing.JFrame {
    
    // VARIABLES GLOBALES
    controller.SistemaAeropuerto sistema = new controller.SistemaAeropuerto();
    javax.swing.table.DefaultTableModel modelo;
    
    // Variables de Control
    String rolActual;
    String dniSeleccionado = ""; // Vital para editar
    
    /**
     * CONSTRUCTOR PRINCIPAL (Recibe el Rol desde el Login)
     */
    public GestionAeropuerto(String rolUsuario) {
        initComponents();
        this.rolActual = rolUsuario;
        misInicios();
        aplicarPermisos(); // Aplicar seguridad según el rol
    }

    /**
     * Constructor por defecto (Por si se ejecuta directo)
     */
    public GestionAeropuerto() {
       this("ADMINISTRADOR");
    }
    
    // --- SEGURIDAD DE ROLES ---
    private void aplicarPermisos() {
        this.setTitle("Sistema Aeropuerto UPN - Usuario: " + rolActual + " (" + java.time.LocalDate.now() + ")");
        
        if (rolActual.equals("AGENTE")) {
            jMenu2.setVisible(false);   // Oculta menú Administración
            jButton1.setEnabled(false); // Bloquea Eliminar
            btnEditar.setEnabled(false); // Bloquea Editar
            btnTicket.setEnabled(true);  // Permite Ticket
        } 
        else if (rolActual.equals("SUPERVISOR")) {
            jMenu2.setVisible(true);
            jMenuItem4.setVisible(false); // Oculta Gestión de Usuarios
            jButton1.setEnabled(false); // Bloquea Eliminar Pasajero
        }
    }

    // --- CONFIGURACIÓN INICIAL ---
    private void misInicios() {
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        
        // 1. Configurar Tabla (7 Columnas)
        String[] titulos = {"Nombre", "DNI", "Vuelo", "Equipaje (Kg)", "Estado", "VIP", "Asiento"};
        modelo = new javax.swing.table.DefaultTableModel();
        modelo.setColumnIdentifiers(titulos);
        tblPasajeros.setModel(modelo);
        
        // 2. Cargar Vuelos filtrados
        cargarVuelosEnCombo();
        
        // 3. Estilo
        tblPasajeros.setRowHeight(30);
        tblPasajeros.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        tblPasajeros.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        
        // 4. EVENTO CLIC EN TABLA (Para llenar datos y preparar edición)
        tblPasajeros.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int fila = tblPasajeros.getSelectedRow();
                if (fila >= 0) {
                    txtNombre.setText(tblPasajeros.getValueAt(fila, 0).toString());
                    
                    // GUARDAR DNI ORIGINAL
                    dniSeleccionado = tblPasajeros.getValueAt(fila, 1).toString();
                    txtDocumento.setText(dniSeleccionado);
                    
                    // Equipaje limpio
                    String equi = tblPasajeros.getValueAt(fila, 3).toString().replace(" kg", "");
                    txtEquipaje.setText(equi);
                    
                    // VIP
                    String vipTexto = tblPasajeros.getValueAt(fila, 5).toString();
                    chkVip.setSelected(vipTexto.contains("SI"));
                    
                    // Habilitar edición de DNI
                    txtDocumento.setEditable(true);
                }
            }
        });
        
        pintarTabla();
    }
    
    // Cargar Combo Box filtrando destinos inactivos
    private void cargarVuelosEnCombo() {
        cboVuelos.removeAllItems();
        java.util.List<String> destinosActivos = new java.util.ArrayList<>();
        
        try (java.sql.Connection conn = java.sql.DriverManager.getConnection("jdbc:sqlite:aeropuerto.db");
             java.sql.Statement stmt = conn.createStatement();
             java.sql.ResultSet rs = stmt.executeQuery("SELECT ciudad FROM destinos WHERE estado = 'ACTIVO'")) {
            while(rs.next()) destinosActivos.add(rs.getString("ciudad").toUpperCase());
        } catch(Exception e) {}

        sistema = new controller.SistemaAeropuerto(); // Refrescar datos
        for (model.Vuelo v : sistema.getVuelos()) {
            boolean permitido = destinosActivos.isEmpty();
            for(String dest : destinosActivos) {
                if(dest.equalsIgnoreCase(v.getDestino())) { permitido = true; break; }
            }
            if (permitido) cboVuelos.addItem(v);
        }
    }

    private void pintarTabla() {
        modelo.setRowCount(0); 
        for (Pasajero p : sistema.getPasajeros()) {
            String esVipTexto = p.isEsVip() ? "⭐ SI" : "NO";
            String asiento = (p.getAsiento() == null || p.getAsiento().isEmpty()) ? "-" : p.getAsiento();

            modelo.addRow(new Object[]{
                p.getNombre(), p.getDocumento(), p.getVuelo().getCodigo(),
                p.getEquipaje(), p.getEstado(), esVipTexto, asiento
            });
        }
    }
    
    @Override
    public void dispose() {
        sistema.cerrarConexion();
        super.dispose();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtDocumento = new javax.swing.JTextField();
        txtNombre = new javax.swing.JTextField();
        btnAvanzar = new javax.swing.JButton();
        btnRegistrar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblPasajeros = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtAlertas = new javax.swing.JTextArea();
        cboVuelos = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtEquipaje = new javax.swing.JTextField();
        btnEditar = new javax.swing.JButton();
        btnTicket = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        btnTicket1 = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        chkVip = new javax.swing.JCheckBox();
        btnAnularAction = new javax.swing.JButton();
        lblFondo = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("Nombre");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 30, -1, -1));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel2.setText("DNI");
        getContentPane().add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 30, -1, -1));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setText("Vuelo");
        getContentPane().add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(300, 80, -1, -1));

        txtDocumento.addActionListener(this::txtDocumentoActionPerformed);
        getContentPane().add(txtDocumento, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 30, 150, 30));

        txtNombre.addActionListener(this::txtNombreActionPerformed);
        getContentPane().add(txtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(120, 30, 142, 30));

        btnAvanzar.setBackground(new java.awt.Color(255, 255, 204));
        btnAvanzar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnAvanzar.setText("Avanzar Etapa");
        btnAvanzar.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        btnAvanzar.addActionListener(this::btnAvanzarActionPerformed);
        getContentPane().add(btnAvanzar, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 270, 180, 70));

        btnRegistrar.setBackground(new java.awt.Color(102, 153, 0));
        btnRegistrar.setFont(new java.awt.Font("Trebuchet MS", 1, 18)); // NOI18N
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.setText("Registrar");
        btnRegistrar.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);
        getContentPane().add(btnRegistrar, new org.netbeans.lib.awtextra.AbsoluteConstraints(580, 30, 130, 70));

        tblPasajeros.setBackground(new java.awt.Color(153, 204, 255));
        tblPasajeros.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        tblPasajeros.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        tblPasajeros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblPasajeros.setToolTipText("");
        jScrollPane1.setViewportView(tblPasajeros);

        getContentPane().add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 160, 450, -1));

        txtAlertas.setBackground(new java.awt.Color(153, 204, 255));
        txtAlertas.setColumns(20);
        txtAlertas.setFont(new java.awt.Font("Segoe UI", 2, 14)); // NOI18N
        txtAlertas.setRows(5);
        txtAlertas.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Detalle del Pasajero", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI Black", 2, 14))); // NOI18N
        txtAlertas.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        jScrollPane2.setViewportView(txtAlertas);

        getContentPane().add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 200, 450, 351));

        cboVuelos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cboVuelos, new org.netbeans.lib.awtextra.AbsoluteConstraints(360, 80, 150, 30));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setText("Equipaje (Kg)");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 80, -1, -1));
        getContentPane().add(txtEquipaje, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 80, 100, 30));

        btnEditar.setBackground(new java.awt.Color(255, 153, 51));
        btnEditar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnEditar.setText("Editar");
        btnEditar.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        btnEditar.addActionListener(this::btnEditarActionPerformed);
        getContentPane().add(btnEditar, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 590, 220, 60));

        btnTicket.setBackground(new java.awt.Color(102, 153, 0));
        btnTicket.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnTicket.setForeground(new java.awt.Color(255, 255, 255));
        btnTicket.setText("Imprimir Ticket");
        btnTicket.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        btnTicket.addActionListener(this::btnTicketActionPerformed);
        getContentPane().add(btnTicket, new org.netbeans.lib.awtextra.AbsoluteConstraints(770, 580, 210, 50));

        jButton1.setBackground(new java.awt.Color(204, 0, 0));
        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jButton1.setText("Eliminar");
        jButton1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        jButton1.addActionListener(this::jButton1ActionPerformed);
        getContentPane().add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 590, 220, 60));

        btnTicket1.setBackground(new java.awt.Color(0, 153, 255));
        btnTicket1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnTicket1.setForeground(new java.awt.Color(255, 255, 255));
        btnTicket1.setText("Reporte Vuelos");
        btnTicket1.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        btnTicket1.addActionListener(this::btnTicket1ActionPerformed);
        getContentPane().add(btnTicket1, new org.netbeans.lib.awtextra.AbsoluteConstraints(1010, 580, 210, 50));

        jLabel5.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        jLabel5.setText("Buscar por DNI");
        getContentPane().add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 700, 130, 30));

        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });
        getContentPane().add(txtBuscar, new org.netbeans.lib.awtextra.AbsoluteConstraints(200, 700, 280, 30));

        jButton2.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        jButton2.setText("Exportar CSV");
        jButton2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        jButton2.addActionListener(this::jButton2ActionPerformed);
        getContentPane().add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(920, 690, 160, 40));

        jButton3.setBackground(new java.awt.Color(0, 153, 51));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 8)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("Actualizar");
        jButton3.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        jButton3.addActionListener(this::jButton3ActionPerformed);
        getContentPane().add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 110, 70, 30));

        chkVip.setText("Pasajero VIP");
        getContentPane().add(chkVip, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 120, -1, -1));

        btnAnularAction.setBackground(new java.awt.Color(102, 153, 255));
        btnAnularAction.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnAnularAction.setForeground(new java.awt.Color(0, 0, 0));
        btnAnularAction.setText("Anular Check-in");
        btnAnularAction.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnAnularAction.addActionListener(this::btnAnularActionActionPerformed);
        getContentPane().add(btnAnularAction, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 400, 180, 70));

        lblFondo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblFondo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/img/Fondo.jpg"))); // NOI18N
        lblFondo.setText("jLabel4");
        getContentPane().add(lblFondo, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1260, 670));

        jMenu1.setText("SISTEMA");
        jMenuBar1.add(jMenu1);

        jMenu2.setText("ADMINISTRACIÓN");

        jMenuItem1.setText("Gestión de Aerolíneas");
        jMenuItem1.addActionListener(this::jMenuItem1ActionPerformed);
        jMenu2.add(jMenuItem1);

        jMenuItem2.setText("Gestión de Destinos");
        jMenuItem2.addActionListener(this::jMenuItem2ActionPerformed);
        jMenu2.add(jMenuItem2);

        jMenuItem3.setText("Historial de Operaciones");
        jMenuItem3.addActionListener(this::jMenuItem3ActionPerformed);
        jMenu2.add(jMenuItem3);

        jMenuItem4.setText("Gestión de Usuarios");
        jMenuItem4.addActionListener(this::jMenuItem4ActionPerformed);
        jMenu2.add(jMenuItem4);

        jMenuItem5.setText("Gestión de Vuelos");
        jMenuItem5.addActionListener(this::jMenuItem5ActionPerformed);
        jMenu2.add(jMenuItem5);

        jMenuItem8.setText("Ver Incidencias");
        jMenuItem8.addActionListener(this::jMenuItem8ActionPerformed);
        jMenu2.add(jMenuItem8);

        jMenuBar1.add(jMenu2);

        jMenu4.setText("AYUDA");

        jMenuItem6.setText("Manual de Usuario");
        jMenuItem6.addActionListener(this::jMenuItem6ActionPerformed);
        jMenu4.add(jMenuItem6);

        jMenuItem7.setText("Reportar Incidencia");
        jMenuItem7.addActionListener(this::jMenuItem7ActionPerformed);
        jMenu4.add(jMenuItem7);

        jMenuBar1.add(jMenu4);

        setJMenuBar(jMenuBar1);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtDocumentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDocumentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDocumentoActionPerformed

    private void txtNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
      String nom = txtNombre.getText();
        String doc = txtDocumento.getText();
        String pesoTexto = txtEquipaje.getText(); 
        boolean esVip = chkVip.isSelected(); 

        if(cboVuelos.getSelectedItem() != null && !nom.isEmpty() && !doc.isEmpty() && !pesoTexto.isEmpty()){
            if (!doc.matches("[0-9]+")) {
                JOptionPane.showMessageDialog(this, "El DNI debe contener solo números.");
                return; 
            }
            try {
                double peso = Double.parseDouble(pesoTexto); 
                if (peso > 23.0) {
                    int pagar = JOptionPane.showConfirmDialog(this, 
                        "⚠️ EXCESO DE EQUIPAJE (" + peso + "kg)\n¿Acepta pagar el cobro extra?", 
                        "Control", JOptionPane.YES_NO_OPTION);
                    if (pagar == JOptionPane.NO_OPTION) return;
                }

                model.Vuelo v = (model.Vuelo) cboVuelos.getSelectedItem(); 
                
                // Guardamos VIP
                if (sistema.registrarPasajero(nom, doc, peso, v, esVip)) {
                    pintarTabla(); 
                    txtNombre.setText(""); txtDocumento.setText(""); txtEquipaje.setText(""); chkVip.setSelected(false);
                    JOptionPane.showMessageDialog(this, "Pasajero registrado con éxito.");
                } else {
                    JOptionPane.showMessageDialog(this, "ERROR: El DNI ya existe.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "El peso debe ser un número.");
            }
        } else {
             JOptionPane.showMessageDialog(this, "Complete todos los campos");
        }
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnAvanzarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvanzarActionPerformed

        int fila = tblPasajeros.getSelectedRow();
        if (fila >= 0) {
            Pasajero p = sistema.getPasajeros().get(fila);
            p.avanzarEtapa();
            sistema.actualizarEstadoPasajero(p.getDocumento(), p.getEstado().toString());
            pintarTabla(); 
            txtAlertas.setText(">>> REPORTE <<<\n" + 
                               "Pasajero: " + p.getNombre() + "\n" +
                               "Estado: " + p.getEstado() + "\n" +
                               "Mensaje: " + p.getMensajeAlerta());
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un pasajero.");
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAvanzarActionPerformed

    private void btnTicketActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTicketActionPerformed
                                                
       int fila = tblPasajeros.getSelectedRow();
        
        if (fila >= 0) {
            model.Pasajero p = sistema.getPasajeros().get(fila);

            // --- BLOQUEO DE SEGURIDAD ---
            // Si el estado es CANCELADO, prohibimos imprimir
            if (p.getEstado().toString().equals("CANCELADO")) {
                javax.swing.JOptionPane.showMessageDialog(this, 
                    "⛔ ERROR: VUELO ANULADO ⛔\nEste pasajero canceló su viaje.\nNo se puede emitir Boarding Pass.", 
                    "Operación Prohibida", javax.swing.JOptionPane.ERROR_MESSAGE);
                return; // DETIENE EL CÓDIGO AQUÍ
            }
            // -------------------------------------------------------
            
            String asientoAsignado = "";
            
            Object[] opciones = {"Automático", "Manual"};
            int seleccion = JOptionPane.showOptionDialog(this, "Asignación de Asiento", "Ticket",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

            if (seleccion == 1) { 
                asientoAsignado = JOptionPane.showInputDialog(this, "Ingrese asiento (Ej: 14A):");
                if (asientoAsignado == null || asientoAsignado.trim().isEmpty()) return;
            } else {
                int f = (int)(Math.random() * 30) + 1;
                char l = (char)('A' + Math.random() * 6);
                asientoAsignado = f + "" + l;
            }
            
            p.setAsiento(asientoAsignado.toUpperCase());
            String nombreArchivo = "BOARDING_PASS_" + p.getDocumento() + ".txt";
            
            try {
                java.io.FileWriter escritor = new java.io.FileWriter(nombreArchivo);
                java.io.PrintWriter impresora = new java.io.PrintWriter(escritor);
                
                impresora.println("****************************************");
                impresora.println("      TARJETA DE EMBARQUE / BOARDING    ");
                impresora.println("****************************************");
                impresora.println(" FECHA:       " + java.time.LocalDate.now());
                impresora.println("----------------------------------------");
                if (p.isEsVip()) impresora.println(" CLASE:       ⭐⭐ VIP GOLD ⭐⭐");
                else impresora.println(" CLASE:       ECONÓMICA");
                impresora.println(" PASAJERO:    " + p.getNombre().toUpperCase());
                impresora.println(" DOC ID:      " + p.getDocumento());
                impresora.println(" VUELO:       " + p.getVuelo().getCodigo());
                impresora.println(" DESTINO:     " + p.getVuelo().getDestino().toUpperCase());
                impresora.println("----------------------------------------");
                impresora.println(" ASIENTO:     " + p.getAsiento() + "   <-- (Confirmado)");
                
                // DETALLE PRECIO ACTUALIZADO
                double total = p.calcularCostoTotal();
                impresora.println(" PRECIO VUELO:   $" + p.getVuelo().getPrecio());
                if(p.isEsVip()) impresora.println(" EXTRA VIP:      +$100.00"); // Actualizado texto
                if(p.getEquipaje() > 23.0) impresora.println(" EXTRA EQUIPAJE: +$50.00");
                impresora.println(" TOTAL A PAGAR:  $" + total);
                
                impresora.println("****************************************");
                impresora.println(" [QR] ||| || |||| || ||| ||||"); 
                impresora.close();
                
                pintarTabla();
                JOptionPane.showMessageDialog(this, "Ticket generado exitosamente.\nArchivo: " + nombreArchivo);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona un pasajero.");
        }
    
          // TODO add your handling code here:
    }//GEN-LAST:event_btnTicketActionPerformed

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
      
      
        int fila = tblPasajeros.getSelectedRow();
        if (fila >= 0 && !dniSeleccionado.isEmpty()) {
            Pasajero p = sistema.getPasajeros().get(fila);
            
            if (!txtNombre.getText().isEmpty()) {
                p.setNombre(txtNombre.getText());
                p.setDocumento(txtDocumento.getText());
                p.setEsVip(chkVip.isSelected());
                
                try { p.setEquipaje(Double.parseDouble(txtEquipaje.getText())); } catch(Exception e) {}
                p.setVuelo((model.Vuelo) cboVuelos.getSelectedItem());
                
                // Actualizamos en BD
                sistema.actualizarPasajeroEnBD(p, dniSeleccionado);
                
                pintarTabla();
                txtNombre.setText(""); txtDocumento.setText(""); txtEquipaje.setText(""); chkVip.setSelected(false);
                txtDocumento.setEditable(true);
                dniSeleccionado = "";
                
                JOptionPane.showMessageDialog(this, "Cambios guardados.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Primero haz clic en la tabla.");
        }
       // TODO add your handling code here:
    }//GEN-LAST:event_btnEditarActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

        int fila = tblPasajeros.getSelectedRow();
        if (fila >= 0) {
            Pasajero p = sistema.getPasajeros().get(fila);
            int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar a " + p.getNombre() + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                sistema.eliminarPasajero(p.getDocumento()); 
                pintarTabla();
                JOptionPane.showMessageDialog(this, "Eliminado.");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Selecciona a alguien.");
        }
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void btnTicket1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTicket1ActionPerformed
                                          
       new ReporteVuelos(sistema).setVisible(true);
       
    }//GEN-LAST:event_btnTicket1ActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
                                          
       new VentanaAerolineas().setVisible(true);
       
        }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
     String busqueda = txtBuscar.getText().toLowerCase();
        modelo.setRowCount(0);
        for (model.Pasajero p : sistema.getPasajeros()) {
            if (p.getDocumento().contains(busqueda) || p.getNombre().toLowerCase().contains(busqueda)) {
                String esVip = p.isEsVip() ? "⭐ SI" : "NO";
                String asiento = (p.getAsiento()==null)?"-":p.getAsiento();
                modelo.addRow(new Object[]{
                    p.getNombre(), p.getDocumento(), p.getVuelo().getCodigo(), 
                    p.getEquipaje(), p.getEstado(), esVip, asiento
                });
            }
        
        }  // TODO add your handling code here:
    }//GEN-LAST:event_txtBuscarKeyReleased

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed

        try {
            java.io.FileWriter excel = new java.io.FileWriter("REPORTE_GENERAL.csv");
            excel.write("NOMBRE,DNI,VUELO,EQUIPAJE,ESTADO,VIP,ASIENTO\n"); 
            for (int i = 0; i < tblPasajeros.getRowCount(); i++) {
                for (int j = 0; j < tblPasajeros.getColumnCount(); j++) {
                    excel.write(tblPasajeros.getValueAt(i, j).toString() + ",");
                }
                excel.write("\n");
            }
            excel.close();
            JOptionPane.showMessageDialog(this, "Exportado a REPORTE_GENERAL.csv");
        } catch (Exception e) {}
      
           // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
new VentanaDestinos().setVisible(true);
// TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
      // ABRE LA VENTANA DE HISTORIAL
        new VentanaHistorial().setVisible(true);
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
    cargarVuelosEnCombo();
        JOptionPane.showMessageDialog(this, "Lista actualizada.");
// TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
// Abre la ventana de gestión de usuarios
        new VentanaUsuarios().setVisible(true);       // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void btnAnularActionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnularActionActionPerformed
    int fila = tblPasajeros.getSelectedRow();
        
        if (fila >= 0) {
            model.Pasajero p = sistema.getPasajeros().get(fila);
            
            int confirm = javax.swing.JOptionPane.showConfirmDialog(this, 
                "¿Anular el viaje de " + p.getNombre() + "?", "Confirmar", 
                javax.swing.JOptionPane.YES_NO_OPTION);
            
            if (confirm == javax.swing.JOptionPane.YES_OPTION) {
                // 1. Guardar en BD
                sistema.actualizarEstadoPasajero(p.getDocumento(), "CANCELADO");
                
                // 2. Actualizar visualmente (Usando el método auxiliar que creamos en Pasajero.java)
                p.setEstadoString("CANCELADO"); 
                
                // 3. Repintar
                pintarTabla();
                javax.swing.JOptionPane.showMessageDialog(this, "Check-in anulado (Estado: CANCELADO).");
            }
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un pasajero.");
        }
            // TODO add your handling code here:
    }//GEN-LAST:event_btnAnularActionActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
    new VentanaVuelos().setVisible(true);        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed

        String manual = "";
        
        // 1. MANUAL PARA EL ADMINISTRADOR
        if (rolActual.equals("ADMINISTRADOR")) {
            manual = """
                     === MANUAL DE ADMINISTRADOR ===
                     
                     1. GESTIÓN DE USUARIOS:
                        - Puede crear nuevas cuentas para Agentes y Supervisores.
                        - Puede eliminar o editar credenciales.
                     
                     2. GESTIÓN DE OPERACIONES:
                        - Crear y configurar Aerolíneas y Destinos.
                        - Programar nuevos Vuelos.
                     
                     3. AUDITORÍA:
                        - Acceso total al Historial de Operaciones.
                        - Exportación de reportes completos.
                     """;
        } 
        // 2. MANUAL PARA EL SUPERVISOR
        else if (rolActual.equals("SUPERVISOR")) {
            manual = """
                     === MANUAL DE SUPERVISOR ===
                     
                     1. GESTIÓN DE VUELOS:
                        - Puede modificar horarios de vuelos.
                        - Puede cerrar vuelos (eliminar de lista activa).
                     
                     2. MONITOREO:
                        - Visualizar reporte de manifiesto de pasajeros.
                        - Revisar historial de operaciones del día.
                        - Gestionar incidencias reportadas.
                     """;
        } 
        // 3. MANUAL PARA EL AGENTE (ASESOR)
        else {
            manual = """
                     === MANUAL DE AGENTE / ASESOR ===
                     
                     1. ATENCIÓN AL PASAJERO:
                        - Registrar pasajeros (DNI, Nombre, Equipaje).
                        - El sistema alertará si hay EXCESO DE EQUIPAJE (>23kg).
                     
                     2. EMISIÓN DE TICKETS:
                        - Seleccionar asiento (Manual o Automático).
                        - Imprimir Boarding Pass (Genera archivo).
                     
                     3. INCIDENCIAS:
                        - Use el botón 'Anular' solo si el pasajero cancela el viaje.
                        - Reporte problemas técnicos en el menú Ayuda.
                     """;
        }

        // Muestra el manual correspondiente en una ventana grande
        javax.swing.JTextArea textArea = new javax.swing.JTextArea(manual);
        textArea.setEditable(false);
        textArea.setFont(new java.awt.Font("Monospaced", 0, 14));
        
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(500, 400));
        
        javax.swing.JOptionPane.showMessageDialog(this, scrollPane, "Manual de Usuario - " + rolActual, javax.swing.JOptionPane.INFORMATION_MESSAGE);
    
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
String incidencia = javax.swing.JOptionPane.showInputDialog("Describa el problema o incidencia:");
    
    if(incidencia != null && !incidencia.isEmpty()) {
        // LLAMAMOS AL SISTEMA PARA GUARDAR EN LA BD
        if (sistema.registrarIncidencia(incidencia)) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Incidencia guardada en la Base de Datos.\n" +
                "Ticket de soporte generado exitosamente.");
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Error al guardar incidencia.");
        }
    }
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
new VentanaIncidencias().setVisible(true);
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    /**
     * @param args the command line arguments
     */
public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        java.awt.EventQueue.invokeLater(() -> new GestionAeropuerto().setVisible(true));
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnularAction;
    private javax.swing.JButton btnAvanzar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnTicket;
    private javax.swing.JButton btnTicket1;
    private javax.swing.JComboBox<Object> cboVuelos;
    private javax.swing.JCheckBox chkVip;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblFondo;
    private javax.swing.JTable tblPasajeros;
    private javax.swing.JTextArea txtAlertas;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtDocumento;
    private javax.swing.JTextField txtEquipaje;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
    }

   
