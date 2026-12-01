package Implement;

public class TipoEvento {
    private String nombre;
    private LD_NormalEvent LE;

    public TipoEvento() {
        nombre = "";
        LE = new LD_NormalEvent();
    }

    public TipoEvento(String nombre) {
        this.nombre = nombre;
        LE = new LD_NormalEvent();
    }

    public void mostrar() {
        System.out.println("Tipo: " + nombre + " (" + LE.nroNodos() + " eventos)");
    }

    public void mostrarEventos() {
        mostrar();
        NodoEvent aux = LE.getE();
        while (aux != null) {
            Evento e = aux.getEv();
            System.out.println(" - " + e.getId() + " - " + e.getNombre() + " (" + e.getEstado() + ")");
            aux = aux.getSig();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public LD_NormalEvent getLE() {
        return LE;
    }

    public void setLE(LD_NormalEvent LE) {
        this.LE = LE;
    }
}
