package Implement;

public class NodoTipo {
    private TipoEvento tipo;
    private NodoTipo izq;
    private NodoTipo der;

    public NodoTipo() {
        tipo = new TipoEvento();
        izq = null;
        der = null;
    }

    public NodoTipo(TipoEvento tipo) {
        this.tipo = tipo;
        izq = null;
        der = null;
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public void setTipo(TipoEvento tipo) {
        this.tipo = tipo;
    }

    public NodoTipo getIzq() {
        return izq;
    }

    public void setIzq(NodoTipo izq) {
        this.izq = izq;
    }

    public NodoTipo getDer() {
        return der;
    }

    public void setDer(NodoTipo der) {
        this.der = der;
    }
}
