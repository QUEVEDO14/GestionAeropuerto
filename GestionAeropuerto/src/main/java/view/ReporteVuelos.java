package view;

import controller.SistemaAeropuerto;
import model.Pasajero;
import model.Vuelo;
import javax.swing.table.DefaultTableModel;

public class ReporteVuelos extends javax.swing.JFrame {
    
    
// Referencia al sistema y modelo de tabla
    SistemaAeropuerto sistema;
    DefaultTableModel modelo;

    public ReporteVuelos() {
        initComponents();
    }

    // Constructor principal
    public ReporteVuelos(SistemaAeropuerto sistemaRecibido) {
        initComponents(); 
        this.sistema = sistemaRecibido;
        
        this.setLocationRelativeTo(null);
        this.setTitle("Reporte Dinámico de Vuelos (RF22)");
        this.setDefaultCloseOperation(javax.swing.JFrame.DISPOSE_ON_CLOSE);
        
        configurarTabla();
        cargarComboVuelos();
        filtrarPorVuelo();
    }
     // Configura columnas de la tabla
    private void configurarTabla() {
        modelo = new DefaultTableModel();
        modelo.addColumn("Pasajero");
        modelo.addColumn("DNI");
        modelo.addColumn("Estado Actual");
        modelo.addColumn("Equipaje");
        modelo.addColumn("Destino");
        modelo.addColumn("Total Pagado ($)");
        tblReporte.setModel(modelo);
    }
    
    private void cargarComboVuelos() {
        cboFiltroVuelo.removeAllItems();
        cboFiltroVuelo.addItem("--- TODOS LOS VUELOS ---");
        
        // Carga lista de vuelos al ComboBox
        for (Vuelo v : sistema.getVuelos()) {
            cboFiltroVuelo.addItem(v.getCodigo() + " - " + v.getDestino());
        }
    }
    // Filtro dinámico de pasajeros por vuelo seleccionado
   private void filtrarPorVuelo() {
    if (sistema == null) return;
    
    modelo.setRowCount(0); 
    
    String seleccion = (String) cboFiltroVuelo.getSelectedItem();
    if (seleccion == null) seleccion = "--- TODOS LOS VUELOS ---";
    
    for (Pasajero p : sistema.getPasajeros()) {
        String codigoVueloPasajero = p.getVuelo().getCodigo();
        
        // Filtro inteligente
        if (seleccion.equals("--- TODOS LOS VUELOS ---") || seleccion.contains(codigoVueloPasajero)) {
            
            // Calculamos el total pagado para mostrarlo
            double total = p.calcularCostoTotal();
            
            modelo.addRow(new Object[]{
                p.getNombre(),
                p.getDocumento(),
                p.getEstado(),
                p.getEquipaje() + " kg",
                p.getVuelo().getDestino(),
                "$" + total
            });
        }
    }
    
    // --------------- ESTADÍSTICAS ---------------
    int totalPax = modelo.getRowCount();
    double totalDinero = 0;

    for (int i = 0; i < totalPax; i++) {
        String precioStr = modelo.getValueAt(i, 5).toString().replace("$", "");
        totalDinero += Double.parseDouble(precioStr);
    }

    lblTotal.setText("ESTADÍSTICAS: Total Pasajeros: " 
            + totalPax + "  |  Ingresos del Vuelo: $" + totalDinero);
    // ----------------------------------------------------
}

   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblReporte = new javax.swing.JTable();
        jBMenu = new javax.swing.JButton();
        cboFiltroVuelo = new javax.swing.JComboBox<>();
        btnConsultar = new javax.swing.JButton();
        lblTotal = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        jLabel1.setText("SELECCIONE VUELO");
        getContentPane().add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 40, -1, -1));

        tblReporte.setBackground(new java.awt.Color(153, 204, 255));
        tblReporte.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(tblReporte);

        getContentPane().add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 160, 870, 380));

        jBMenu.setBackground(new java.awt.Color(204, 51, 0));
        jBMenu.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jBMenu.setForeground(new java.awt.Color(255, 255, 255));
        jBMenu.setText("VOLVER AL MENÚ");
        jBMenu.setBorder(javax.swing.BorderFactory.createCompoundBorder());
        jBMenu.addActionListener(this::jBMenuActionPerformed);
        getContentPane().add(jBMenu, new org.netbeans.lib.awtextra.AbsoluteConstraints(750, 50, 180, 70));

        cboFiltroVuelo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        getContentPane().add(cboFiltroVuelo, new org.netbeans.lib.awtextra.AbsoluteConstraints(250, 40, 170, 30));

        btnConsultar.setBackground(new java.awt.Color(255, 204, 0));
        btnConsultar.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        btnConsultar.setForeground(new java.awt.Color(51, 51, 51));
        btnConsultar.setText("CONSULTAR");
        btnConsultar.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnConsultar.addActionListener(this::btnConsultarActionPerformed);
        getContentPane().add(btnConsultar, new org.netbeans.lib.awtextra.AbsoluteConstraints(60, 90, 150, 50));

        lblTotal.setFont(new java.awt.Font("Segoe UI", 3, 18)); // NOI18N
        lblTotal.setText("jLabel2");
        getContentPane().add(lblTotal, new org.netbeans.lib.awtextra.AbsoluteConstraints(70, 550, 540, -1));

        jLabel4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Fondo.jpg"))); // NOI18N
        jLabel4.setText("jLabel4");
        getContentPane().add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 990, 600));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jBMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBMenuActionPerformed
                                      
        this.dispose();
        // TODO add your handling code here:
    }//GEN-LAST:event_jBMenuActionPerformed

    private void btnConsultarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConsultarActionPerformed
    filtrarPorVuelo();        
    // TODO add your handling code here:
    }//GEN-LAST:event_btnConsultarActionPerformed
    public static void main(String args[]) {
       try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {}

        java.awt.EventQueue.invokeLater(() -> new ReporteVuelos().setVisible(true));
    }
    
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnConsultar;
    private javax.swing.JComboBox<String> cboFiltroVuelo;
    private javax.swing.JButton jBMenu;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblTotal;
    private javax.swing.JTable tblReporte;
    // End of variables declaration//GEN-END:variables
}
