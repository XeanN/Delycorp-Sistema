package view;

import dao.*;
import model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.HashMap;

public class AdminView extends JFrame {

    JTable tablaProductos, tablaProveedores, tablaCompras;
    DefaultTableModel modeloProductos, modeloProveedores, modeloCompras;

    public AdminView() {

        setTitle("Panel de Administrador");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 🔥 PANEL SUPERIOR (TÍTULO + BOTÓN)
        JPanel panelTop = new JPanel(new BorderLayout());

        JLabel titulo = new JLabel("PANEL ADMINISTRADOR", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JButton btnCerrar = new JButton("Cerrar Sesión");
        btnCerrar.setBackground(Color.DARK_GRAY);
        btnCerrar.setForeground(Color.WHITE);

        panelTop.add(titulo, BorderLayout.CENTER);
        panelTop.add(btnCerrar, BorderLayout.EAST);

        add(panelTop, BorderLayout.NORTH);

        // ================= TABS =================
        JTabbedPane tabs = new JTabbedPane();

        // ================= PRODUCTOS =================
        modeloProductos = new DefaultTableModel(
                new String[] { "ID", "Nombre", "Marca", "Precio", "Stock" }, 0);

        tablaProductos = new JTable(modeloProductos);

        JPanel panelProductos = new JPanel(new BorderLayout());
        panelProductos.add(new JScrollPane(tablaProductos), BorderLayout.CENTER);

        JButton btnAgregar = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnStock = new JButton("Actualizar Stock");

        JPanel panelBtns = new JPanel();
        panelBtns.add(btnAgregar);
        panelBtns.add(btnEliminar);
        panelBtns.add(btnStock);

        panelProductos.add(panelBtns, BorderLayout.SOUTH);
        tabs.add("Productos", panelProductos);

        // ================= PROVEEDORES =================
        modeloProveedores = new DefaultTableModel(
                new String[] { "ID", "Nombre", "Teléfono" }, 0);

        tablaProveedores = new JTable(modeloProveedores);

        JPanel panelProv = new JPanel(new BorderLayout());
        panelProv.add(new JScrollPane(tablaProveedores), BorderLayout.CENTER);

        JButton btnNuevoProv = new JButton("Agregar Proveedor");
        JButton btnEliminarProv = new JButton("Eliminar Proveedor");

        JPanel panelBtnsProv = new JPanel();
        panelBtnsProv.add(btnNuevoProv);
        panelBtnsProv.add(btnEliminarProv);

        panelProv.add(panelBtnsProv, BorderLayout.SOUTH);
        tabs.add("Proveedores", panelProv);

        // ================= COMPRAS =================
        modeloCompras = new DefaultTableModel(
                new String[] { "ID", "Producto", "Proveedor", "Cantidad", "Precio", "Fecha" }, 0);

        tablaCompras = new JTable(modeloCompras);

        JPanel panelCompras = new JPanel(new BorderLayout());
        panelCompras.add(new JScrollPane(tablaCompras), BorderLayout.CENTER);

        tabs.add("Compras", panelCompras);

        add(tabs, BorderLayout.CENTER);

        // ================= EVENTOS =================
        btnAgregar.addActionListener(e -> agregarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnStock.addActionListener(e -> actualizarStock());

        btnNuevoProv.addActionListener(e -> agregarProveedor());
        btnEliminarProv.addActionListener(e -> eliminarProveedor());

        // 🔥 EVENTO CERRAR SESIÓN
        btnCerrar.addActionListener(e -> {
            int op = JOptionPane.showConfirmDialog(
                    this,
                    "¿Cerrar sesión?",
                    "Confirmar",
                    JOptionPane.YES_NO_OPTION);

            if (op == JOptionPane.YES_OPTION) {
                new LoginView().setVisible(true);
                dispose();
            }
        });

        cargarProductos();
        cargarProveedores();
        cargarCompras();
    }

    // ================= PRODUCTOS =================
    private void cargarProductos() {
        modeloProductos.setRowCount(0);
        for (Producto p : ProductoDAO.listar()) {
            modeloProductos.addRow(new Object[] {
                    p.getId(), p.getNombre(), p.getMarca(),
                    p.getPrecio(), p.getStock()
            });
        }
    }

    private void agregarProducto() {
        try {
            String idStr = JOptionPane.showInputDialog("ID");
            if (idStr == null)
                return;

            int id = Integer.parseInt(idStr);
            String nombre = JOptionPane.showInputDialog("Nombre");
            String marca = JOptionPane.showInputDialog("Marca");
            String precioStr = JOptionPane.showInputDialog("Precio");
            String stockStr = JOptionPane.showInputDialog("Stock");

            if (nombre == null || marca == null || precioStr == null || stockStr == null)
                return;

            double precio = Double.parseDouble(precioStr);
            int stock = Integer.parseInt(stockStr);

            ProductoDAO.insertar(new Producto(id, nombre, marca, precio, stock));
            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al agregar producto");
        }
    }

    private void eliminarProducto() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto");
            return;
        }

        int id = (int) modeloProductos.getValueAt(fila, 0);

        try (java.sql.Connection con = database.Conexion.conectar();
                java.sql.PreparedStatement ps = con.prepareStatement("DELETE FROM productos WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar producto");
        }

        cargarProductos();
    }

    private void actualizarStock() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto");
            return;
        }

        try {
            int id = (int) modeloProductos.getValueAt(fila, 0);

            String stockStr = JOptionPane.showInputDialog("Nuevo stock");
            if (stockStr == null)
                return;

            int nuevoStock = Integer.parseInt(stockStr);

            ProductoDAO.actualizarStock(id, nuevoStock);
            cargarProductos();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al actualizar stock");
        }
    }

    // ================= PROVEEDORES =================
    private void cargarProveedores() {
        modeloProveedores.setRowCount(0);
        for (Proveedor p : ProveedorDAO.listar()) {
            modeloProveedores.addRow(new Object[] {
                    p.getId(), p.getNombre(), p.getTelefono()
            });
        }
    }

    private void agregarProveedor() {

        String nombre = JOptionPane.showInputDialog("Nombre:");
        String telefono = JOptionPane.showInputDialog("Teléfono:");

        if (nombre == null || nombre.trim().isEmpty() ||
                telefono == null || telefono.trim().isEmpty()) {

            JOptionPane.showMessageDialog(this, "No se permiten campos vacíos");
            return;
        }

        // 🔥 GUARDAR PROVEEDOR
        ProveedorDAO.insertar(new Proveedor(0, nombre, telefono));

        // 🔥 OBTENER ID DEL NUEVO PROVEEDOR
        int proveedorId = ProveedorDAO.obtenerId(nombre);

        // 🔥 LISTA DE PRODUCTOS
        java.util.List<Producto> productos = ProductoDAO.listar();

        JPanel panel = new JPanel(new GridLayout(productos.size(), 1));

        java.util.Map<JCheckBox, Producto> mapa = new HashMap<>();

        for (Producto p : productos) {

            JCheckBox check = new JCheckBox(p.getNombre());
            panel.add(check);

            mapa.put(check, p);
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(panel),
                "Selecciona productos que vende",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION)
            return;

        // 🔥 GUARDAR RELACIONES
        for (JCheckBox check : mapa.keySet()) {

            if (check.isSelected()) {

                Producto p = mapa.get(check);

                String precioStr = JOptionPane.showInputDialog(
                        "Precio de compra para " + p.getNombre());

                try {
                    double precio = Double.parseDouble(precioStr);

                    ProveedorDAO.asignarProducto(proveedorId, p.getId(), precio);

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this, "Precio inválido");
                }
            }
        }

        JOptionPane.showMessageDialog(this, "Proveedor agregado correctamente");

        cargarProveedores();
    }

    private void eliminarProveedor() {
        int fila = tablaProveedores.getSelectedRow();

        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona un proveedor");
            return;
        }

        int id = (int) modeloProveedores.getValueAt(fila, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar proveedor?",
                "Confirmar",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        try (java.sql.Connection con = database.Conexion.conectar();
                java.sql.PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM proveedores WHERE id=?")) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar proveedor");
        }

        cargarProveedores();
    }

    // ================= COMPRAS =================
    private void cargarCompras() {
        modeloCompras.setRowCount(0);
        for (Object[] c : CompraDAO.listar()) {
            modeloCompras.addRow(c);
        }
    }
}