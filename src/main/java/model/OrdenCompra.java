package model;

import java.util.List;

public class OrdenCompra {

    public int id;
    public List<DetalleCompra> detalles;

    public OrdenCompra(int id, List<DetalleCompra> detalles) {
        this.id = id;
        this.detalles = detalles;
    }
}