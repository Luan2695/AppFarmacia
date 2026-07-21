/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package Formularios;
import Principal.frmMenuPrincipal;
import javax.swing.JOptionPane;
import javax.swing.JOptionPane;
import Clases.*;
import Principal.*;
import DAO.*;
import java.math.BigDecimal;
import java.security.Timestamp;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.util.Date;
import javax.swing.JDialog;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.math.RoundingMode;
/**
 *
 * @author angeo
 */
public class dlgVentas extends javax.swing.JDialog {
    private int dni;
    DefaultTableModel tbmDetalleVenta;
    DAOCliente dao_cliente = new DAOCliente(); 
    DAOUsuario dao_usuario = new DAOUsuario();
    DAOVenta dao_venta = new DAOVenta();
    DAODetalleVenta dao_detalleventa = new DAODetalleVenta();
    CConexion conexion = new CConexion();
    ResultSet rs;
    PreparedStatement ps;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(dlgVentas.class.getName());

    /**
     * Creates new form dlgVentas
     */
    public dlgVentas(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
    }
    
    public dlgVentas(int dni) {
        super((java.awt.Frame) null, true); // padre null, modal true
        initComponents();
        this.dni = dni;
        
        }
 // aquí rellenas los campos

    public dlgVentas(frmMenuPrincipal aThis, int dni) {
        super((java.awt.Frame) null, true); // padre null, modal true
        initComponents();
        this.dni = dni;
        LocalDateTime fechaHoraActual = LocalDateTime.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fechaFormateada = fechaHoraActual.format(formato);
        txtDniU.setText(String.valueOf(dni));
        txtFecha.setText(fechaFormateada);
        txtTotalVenta.setText("0.00");
        
    }
    private void actualizarStock(int idVenta) {
        try {
            String sql = "SELECT IdProducto, cantidad FROM TDetalleVenta WHERE IdVenta=?";
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1, idVenta);
            rs = ps.executeQuery();

            while (rs.next()) {
                int idProducto = rs.getInt("IdProducto");
                int cantidad = rs.getInt("cantidad");

                String sqlUpdate = "UPDATE TProducto SET Stock = Stock - ? WHERE IdProducto=?";
                ps = conexion.prepararConsulta(sqlUpdate);
                ps.setInt(1, cantidad);
                ps.setInt(2, idProducto);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar stock: " + e.getMessage());
        }
    }
    
        public void cargarDetalleVentas() {
            try {
                int idventa=Integer.parseInt(lblVenta.getText());
                String sql2 = "SELECT d.IdDetalle,p.Nombre,d.cantidad, d.precio, d.subtotal " +
               "FROM TDetalleVenta d " +
               "JOIN TProducto p ON d.idProducto = p.idProducto " +
               "WHERE d.idVenta=?";
                ps = conexion.prepararConsulta(sql2);
                ps.setInt(1,idventa);
                rs = ps.executeQuery();
                tbmDetalleVenta = (DefaultTableModel) tblDetalleVenta.getModel();
                tbmDetalleVenta.setRowCount(0); // limpiar tabla antes de cargar

                while (rs.next()) {

                      tbmDetalleVenta.addRow(new Object[]{
                          rs.getInt("IdDetalle"),
                          rs.getString("Nombre"),
                          rs.getInt("cantidad"),
                          rs.getBigDecimal("precio").setScale(2, RoundingMode.HALF_UP),
                          rs.getBigDecimal("subtotal").setScale(2, RoundingMode.HALF_UP)
                              });
                          }
                  String sqlTotal = "SELECT SUM(subtotal) AS totalVenta FROM TDetalleVenta WHERE idVenta=?";
                  ps = conexion.prepararConsulta(sqlTotal);
                  ps.setInt(1,idventa);
                  rs = ps.executeQuery();
                  if (rs.next()) {
                      BigDecimal totalventa=rs.getBigDecimal("totalVenta");
                      if (totalventa != null) {
                            txtTotalVenta.setText(totalventa.toString());
                        } else {
                            txtTotalVenta.setText("0.00"); // valor por defecto si está null
}
                  }

            }
                catch (SQLException e) {
                System.out.println("Error de conexión: " +
                    e.getMessage());
            }             
    }// </editor-fold> 
private void generarPDFVenta() {
    try {
        // Nombre del archivo PDF
        String nombreArchivo = "reportes/Venta_" + lblVenta.getText() + ".pdf";

        Document doc = new Document();
        PdfWriter.getInstance(doc, new FileOutputStream(nombreArchivo));
        doc.open();

        // Encabezado
        doc.add(new Paragraph("FarmaSalud", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
        doc.add(new Paragraph("Venta N°: " + lblVenta.getText()));
        doc.add(new Paragraph("Fecha: " + txtFecha.getText()));
        doc.add(new Paragraph("Usuario: " + txtDniU.getText()));
        doc.add(new Paragraph("Cliente: " + txtRazonSocial.getText()));
        doc.add(new Paragraph("Documento: " + cbComprobante.getSelectedItem()));
        doc.add(new Paragraph("Tipo de Pago: " + cbPago.getSelectedItem()));
        doc.add(new Paragraph(" "));

        // Tabla de detalle
        PdfPTable tabla = new PdfPTable(5);
        tabla.addCell("ID");
        tabla.addCell("Producto");
        tabla.addCell("Cantidad");
        tabla.addCell("P. Unit");
        tabla.addCell("Sub. Total");

        for (int i = 0; i < tblDetalleVenta.getRowCount(); i++) {
            if (tblDetalleVenta.getValueAt(i, 0) != null) {
                tabla.addCell(tblDetalleVenta.getValueAt(i, 0).toString());
                tabla.addCell(tblDetalleVenta.getValueAt(i, 1).toString());
                tabla.addCell(tblDetalleVenta.getValueAt(i, 2).toString());
                tabla.addCell(tblDetalleVenta.getValueAt(i, 3).toString());
                tabla.addCell(tblDetalleVenta.getValueAt(i, 4).toString());
            }
        }

        doc.add(tabla);

        // Total
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Total Venta: S/ " + txtTotalVenta.getText(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));

        doc.close();
        java.awt.Desktop.getDesktop().open(new java.io.File(nombreArchivo));

        JOptionPane.showMessageDialog(this, "PDF generado: " + nombreArchivo);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error al generar PDF: " + e.getMessage());
    }
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new javax.swing.JPanel();
        btnEliminarDetalle = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDetalleVenta = new javax.swing.JTable();
        txtTotalVenta = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        cmbProductos = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        spnCantidad = new javax.swing.JSpinner();
        btnAgregar = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        cbComprobante = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cbPago = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtDni = new javax.swing.JTextField();
        txtRazonSocial = new javax.swing.JTextField();
        btnClientes = new javax.swing.JButton();
        btnFiltrar = new javax.swing.JButton();
        chbDescuento = new javax.swing.JCheckBox();
        btnRegistrarVenta = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        btnFinalizar = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        txtDniU = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        lblTitulo = new javax.swing.JLabel();
        lblVenta = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        btnEliminarDetalle.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/minus-4-16.png"))); // NOI18N
        btnEliminarDetalle.addActionListener(this::btnEliminarDetalleActionPerformed);

        btnModificar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/edit-2-16.png"))); // NOI18N
        btnModificar.addActionListener(this::btnModificarActionPerformed);

        tblDetalleVenta.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "PRODUCTO", "CANTIDAD", "P. UNIT", "SUB TOTAL"
            }
        ));
        jScrollPane1.setViewportView(tblDetalleVenta);

        txtTotalVenta.setEditable(false);
        txtTotalVenta.setText("0.00");
        txtTotalVenta.addActionListener(this::txtTotalVentaActionPerformed);

        jLabel8.setText("Total Venta");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(txtTotalVenta, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 429, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnModificar)
                .addGap(10, 10, 10)
                .addComponent(btnEliminarDetalle))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnEliminarDetalle, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnModificar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtTotalVenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 20, Short.MAX_VALUE))
        );

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/Logo.png"))); // NOI18N

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel5.setText("Producto");

        cmbProductos.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Paracetamol" }));
        cmbProductos.addActionListener(this::cmbProductosActionPerformed);

        jLabel6.setText("Cantidad");

        spnCantidad.setModel(new javax.swing.SpinnerNumberModel(0, 0, 200, 1));
        spnCantidad.setValue(1);

        btnAgregar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/plus-16.png"))); // NOI18N
        btnAgregar.addActionListener(this::btnAgregarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6))
                .addGap(42, 42, 42)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(spnCantidad)
                        .addGap(64, 64, 64)
                        .addComponent(btnAgregar)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(cmbProductos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 140, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbProductos, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addGap(13, 13, 13)
                        .addComponent(jLabel6))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnAgregar)
                            .addComponent(spnCantidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(2, 2, 2)))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        jPanel1.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setText("Documento");

        cbComprobante.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Factura", "Boleta" }));
        cbComprobante.addActionListener(this::cbComprobanteActionPerformed);

        jLabel2.setText("Tipo Pago");

        cbPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Tarjeta", "Yape" }));
        cbPago.addActionListener(this::cbPagoActionPerformed);

        jLabel4.setText("Cliente");

        txtDni.setText("60319275");
        txtDni.addActionListener(this::txtDniActionPerformed);

        txtRazonSocial.setEditable(false);
        txtRazonSocial.setText("Juan Lara Jimenez");

        btnClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/plus-16.png"))); // NOI18N
        btnClientes.addActionListener(this::btnClientesActionPerformed);

        btnFiltrar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/search-3-16.png"))); // NOI18N
        btnFiltrar.addActionListener(this::btnFiltrarActionPerformed);

        chbDescuento.setText("Descuento");
        chbDescuento.addActionListener(this::chbDescuentoActionPerformed);

        btnRegistrarVenta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/badge-24.png"))); // NOI18N
        btnRegistrarVenta.addActionListener(this::btnRegistrarVentaActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(btnRegistrarVenta)))
                .addGap(41, 41, 41)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(chbDescuento)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(cbPago, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cbComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtDni))
                            .addGap(18, 18, 18)
                            .addComponent(btnFiltrar)
                            .addGap(12, 12, 12)
                            .addComponent(btnClientes))
                        .addComponent(txtRazonSocial)))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cbComprobante, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbPago, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnFiltrar)
                        .addContainerGap())
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel4)
                                .addComponent(txtDni, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnClientes))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtRazonSocial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(chbDescuento)
                                .addContainerGap(12, Short.MAX_VALUE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnRegistrarVenta)
                                .addGap(21, 21, 21))))))
        );

        btnSalir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/exit-24_r.png"))); // NOI18N
        btnSalir.setText("Salir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);

        btnFinalizar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/icons/save-24.png"))); // NOI18N
        btnFinalizar.setText("Finalizar");
        btnFinalizar.addActionListener(this::btnFinalizarActionPerformed);

        jLabel7.setText("Usuario");

        txtDniU.setEditable(false);
        txtDniU.setText("60319275");
        txtDniU.addActionListener(this::txtDniUActionPerformed);

        jLabel9.setText("Fecha");

        txtFecha.setEditable(false);
        txtFecha.setText("12/07/2026");
        txtFecha.addActionListener(this::txtFechaActionPerformed);

        lblTitulo.setFont(new java.awt.Font("Swis721 BlkEx BT", 3, 18)); // NOI18N
        lblTitulo.setText("Venta N°");

        lblVenta.setFont(new java.awt.Font("Swis721 BlkEx BT", 3, 18)); // NOI18N
        lblVenta.setText("00000");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(114, 114, 114)
                        .addComponent(jLabel3))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(106, 106, 106)
                        .addComponent(btnFinalizar)
                        .addGap(74, 74, 74)
                        .addComponent(btnSalir))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(48, 48, 48)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblTitulo, javax.swing.GroupLayout.DEFAULT_SIZE, 118, Short.MAX_VALUE)
                                    .addComponent(txtDniU))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addGap(18, 18, 18)
                                        .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(lblVenta, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTitulo)
                    .addComponent(lblVenta))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtDniU, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(11, 11, 11)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnFinalizar)
                    .addComponent(btnSalir))
                .addGap(23, 23, 23))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEliminarDetalleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarDetalleActionPerformed
        // TODO add your handling code here:
        Integer k = tblDetalleVenta.getSelectedRow();
        System.out.println(k);
        if(k==-1){
           JOptionPane.showMessageDialog(this, "Seleccione un detalle de venta para eliminar.");
           return; 
        }
        int dni=Integer.parseInt(tblDetalleVenta.getValueAt(k, 0).toString());
        String producto=tblDetalleVenta.getValueAt(k, 1).toString();
        
        if (String.valueOf(dni).length()>0){
            // Dialogo de confirmación
            int opcion = JOptionPane.showConfirmDialog(
                null,
                "¿Está seguro de eliminar a:\n"+producto+"?" ,
                "Eliminar Detalle Producto",
                JOptionPane.YES_NO_OPTION);

            if(opcion == JOptionPane.YES_OPTION)
            {
                // Verificar elementos del formulario
                if (dao_detalleventa.eliminarDetalleVenta(dni)){
                    // Mesage emergente
                    JOptionPane.showMessageDialog(this, "Detalle de Venta Eliminado");
                    cargarDetalleVentas();
                }
                else
                    JOptionPane.showMessageDialog(this, "Error");
            } 
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
        }        
               
    }//GEN-LAST:event_btnEliminarDetalleActionPerformed

    private void cmbProductosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbProductosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbProductosActionPerformed

    private void btnAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgregarActionPerformed
        // TODO add your handling code here:
        int idDetalleVenta=0;
        int idventa=Integer.parseInt(lblVenta.getText());
        String producto = cmbProductos.getSelectedItem().toString();
        int idproducto = 0;
        int cantidad= (int) spnCantidad.getValue();
        BigDecimal precio = null;
        int stock = 0;
        String sql="SELECT IdProducto, precio, Stock FROM TProducto WHERE Nombre=?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setString(1,producto);
            rs = ps.executeQuery();
            if (rs.next()) {
                idproducto = rs.getInt("IdProducto");
                precio=rs.getBigDecimal("precio");
                stock=rs.getInt("Stock");
                }}
            catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(cantidad));
        if (cantidad<=stock){
            if (dao_detalleventa.agregarDetalleVenta(new CDetalleVenta(0, idventa, idproducto, cantidad,precio,subtotal))){
                // Mensaje emergente
                JOptionPane.showMessageDialog(this, "Detalle de Venta registrada");
                
                  try {
                      String sql2 = "SELECT d.IdDetalle,p.Nombre,d.cantidad, d.precio, d.subtotal " +
                     "FROM TDetalleVenta d " +
                     "JOIN TProducto p ON d.idProducto = p.idProducto " +
                     "WHERE d.idVenta=?";
                      ps = conexion.prepararConsulta(sql2);
                      ps.setInt(1,idventa);
                      rs = ps.executeQuery();
                      tbmDetalleVenta = (DefaultTableModel) tblDetalleVenta.getModel();
                      tbmDetalleVenta.setRowCount(0); // limpiar tabla antes de cargar
                      
                      while (rs.next()) {

                            tbmDetalleVenta.addRow(new Object[]{
                                rs.getInt("IdDetalle"),
                                rs.getString("Nombre"),
                                rs.getInt("cantidad"),
                                rs.getBigDecimal("precio").setScale(2, RoundingMode.HALF_UP),
                                rs.getBigDecimal("subtotal").setScale(2, RoundingMode.HALF_UP)
                                    });
                                }
                        String sqlTotal = "SELECT SUM(subtotal) AS totalVenta FROM TDetalleVenta WHERE idVenta=?";
                        ps = conexion.prepararConsulta(sqlTotal);
                        ps.setInt(1,idventa);
                        rs = ps.executeQuery();
                        if (rs.next()) {
                            txtTotalVenta.setText(rs.getBigDecimal("totalVenta").toString());
                        }
                  
                  
                  
                  }
                      catch (SQLException e) {
                      System.out.println("Error de conexión: " +
                          e.getMessage());
                  }             
            }
            else
                JOptionPane.showMessageDialog(this, "Error");
        }
        else { 
            JOptionPane.showMessageDialog(this, "No hay suficiente stock");
            spnCantidad.requestFocus();
        }  
        
        
    }//GEN-LAST:event_btnAgregarActionPerformed

    private void chbDescuentoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chbDescuentoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_chbDescuentoActionPerformed

    private void cbComprobanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbComprobanteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbComprobanteActionPerformed

    private void cbPagoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbPagoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cbPagoActionPerformed

    private void txtDniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDniActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDniActionPerformed

    private void btnClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesActionPerformed
        // TODO add your handling code here:
        new dlgGestionClientes(null, true).setVisible(true);
    }//GEN-LAST:event_btnClientesActionPerformed

    private void btnFiltrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrarActionPerformed
        // TODO add your handling code here:
        String razonSocial="";
        String sql = "SELECT RazonSocial FROM TClientes WHERE idCliente=?";
        try {
            ps = conexion.prepararConsulta(sql);
            ps.setInt(1,Integer.parseInt(txtDni.getText()));
            rs = ps.executeQuery();
            if (rs.next()) {
                razonSocial = rs.getString("RazonSocial");
                System.out.println("Nombre es : " + razonSocial);
            }}
            catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        txtRazonSocial.setText(razonSocial);
    }//GEN-LAST:event_btnFiltrarActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnFinalizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarActionPerformed
        // TODO add your handling code here:
        BigDecimal total= new BigDecimal(txtTotalVenta.getText());
        String sql="UPDATE TVenta SET total=? WHERE IdVenta=?";
        try {
           ps = conexion.prepararConsulta(sql);
           ps.setBigDecimal(1, total);
           ps.setInt(2,Integer.parseInt(lblVenta.getText()) );
           ps.execute();
           JOptionPane.showMessageDialog(this, "Venta Finalizada");
       } catch (SQLException e) {
           System.out.println(e.toString());

       }
        actualizarStock(Integer.parseInt(lblVenta.getText()));
        generarPDFVenta();
        this.dispose();
    }//GEN-LAST:event_btnFinalizarActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        // TODO add your handling code here:
        Integer k = tblDetalleVenta.getSelectedRow();
        System.out.println(k);
        if(k==-1){
           JOptionPane.showMessageDialog(this, "Seleccione un detalle de venta para modificar.");
           return; 
        }
        int dni=Integer.parseInt(tblDetalleVenta.getValueAt(k, 0).toString());
        System.out.println(dni);
        dlgModificarDetalleVenta ventana = new dlgModificarDetalleVenta(this, dni);
        ventana.setVisible(true);     
    }//GEN-LAST:event_btnModificarActionPerformed

    private void txtDniUActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtDniUActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtDniUActionPerformed

    private void txtTotalVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTotalVentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTotalVentaActionPerformed

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtFechaActionPerformed

    private void btnRegistrarVentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarVentaActionPerformed
        // TODO add your handling code here:
        int idVenta = 0;
        int idCliente = Integer.parseInt(txtDni.getText());
        long idUsuario=Long.parseLong(txtDniU.getText());
        String fechaTexto=txtFecha.getText();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaHora = LocalDate.parse(fechaTexto, formato);
        java.sql.Timestamp fechaTimestamp = java.sql.Timestamp.valueOf(fechaHora.atStartOfDay());
        BigDecimal total= new BigDecimal(txtTotalVenta.getText());
        boolean descuento= chbDescuento.isSelected();
        String pago= cbPago.getSelectedItem().toString();
        String comprobante= cbComprobante.getSelectedItem().toString();
        
        if (idCliente>0){
            if (dao_venta.agregarVenta(new CVenta(0, idCliente, idUsuario, fechaTimestamp, total, descuento,pago,comprobante))){
                // Mensaje emergente
                JOptionPane.showMessageDialog(this, "Venta registrada");
            }
            else
                JOptionPane.showMessageDialog(this, "Error");
        }
        else { 
            JOptionPane.showMessageDialog(this, "Los campos no pueden ser vacíos");
            txtDni.requestFocus();
        }
        
        String sql = "SELECT MAX(idVenta) AS ultimoId FROM TVenta";
        try {
            ps = conexion.prepararConsulta(sql);
            rs = ps.executeQuery();
            if (rs.next()) {
                idVenta = rs.getInt("ultimoId");
                System.out.println("ID de la última venta: " + idVenta);
            }}
            catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
        lblVenta.setText(String.valueOf(idVenta));
        txtDni.setEditable(false);
        
        String sql1 = "SELECT Nombre FROM TProducto";
        try {
            ps = conexion.prepararConsulta(sql1);
            rs = ps.executeQuery();
            cmbProductos.removeAllItems();
            while (rs.next()) {
                String nombre = rs.getString("Nombre");
                cmbProductos.addItem(nombre);
            }}
            catch (SQLException e) {
            System.out.println("Error de conexión: " +
                e.getMessage());
        }
    }//GEN-LAST:event_btnRegistrarVentaActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                dlgVentas dialog = new dlgVentas(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAgregar;
    private javax.swing.JButton btnClientes;
    private javax.swing.JButton btnEliminarDetalle;
    private javax.swing.JButton btnFiltrar;
    private javax.swing.JButton btnFinalizar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrarVenta;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<String> cbComprobante;
    private javax.swing.JComboBox<String> cbPago;
    private javax.swing.JCheckBox chbDescuento;
    private javax.swing.JComboBox<String> cmbProductos;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblVenta;
    private javax.swing.JSpinner spnCantidad;
    private javax.swing.JTable tblDetalleVenta;
    private javax.swing.JTextField txtDni;
    private javax.swing.JTextField txtDniU;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtRazonSocial;
    private javax.swing.JTextField txtTotalVenta;
    // End of variables declaration//GEN-END:variables
}
