package model;

public class Proveedor {

    private int id;
    private String nombre;
    private String telefono;

    // 🔹 CONSTRUCTOR VACÍO
    public Proveedor() {
    }

    // 🔹 CONSTRUCTOR COMPLETO
    public Proveedor(int id, String nombre, String telefono) {
        this.id = id;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    // 🔹 GETTERS Y SETTERS
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    // 🔹 PARA MOSTRAR EN COMBOBOX (IMPORTANTE)
    @Override
    public String toString() {
        return nombre;
    }
}