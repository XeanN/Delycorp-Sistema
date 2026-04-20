package model;

public class DetalleVenta {
    public Producto producto;
    public int cantidad;

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }
}