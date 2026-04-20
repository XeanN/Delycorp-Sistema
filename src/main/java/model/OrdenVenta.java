package model;

import java.util.List;

public class OrdenVenta {

    public int id;
    public List<DetalleVenta> detalles;

    public OrdenVenta(int id, List<DetalleVenta> detalles) {
        this.id = id;
        this.detalles = detalles;
    }
}