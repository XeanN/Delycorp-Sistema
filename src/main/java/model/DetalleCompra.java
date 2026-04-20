package model;

public class DetalleCompra {

    public Producto producto;
    public int cantidad;

    public DetalleCompra(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }
}