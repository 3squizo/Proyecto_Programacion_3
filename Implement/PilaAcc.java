package Implement;


public class PilaAcc extends VectorAcc {
    private int tope;

    public PilaAcc() {
        super();
        tope = -1;
    }

    public PilaAcc(int MAX) {
        super(MAX);
        tope = -1;
    }

    public boolean esVacia() {
        return tope == -1;
    }

    public boolean esLlena() {
        return tope == MAX - 1;
    }

    public boolean adi(Accion x) {
        if (esLlena() || x == null) {
            return false;
        }
        tope++;
        V[tope] = x;
        return true;
    }

    public Accion eli() {
        if (esVacia()) {
            return null;
        }

        Accion x = V[tope];
        V[tope] = null;
        tope--;

        return x;
    }

    public int nroElem() {
        return tope + 1;
    }

    public boolean llenar(java.util.List<Accion> acciones) {
        if (acciones == null) return false;
        for (Accion accion : acciones) {
            if (!adi(accion)) return false;
        }
        return true;
    }

    public void mostrar() {
        if (esVacia()) {
            System.out.println("Pila vacia");
            return;
        }

        for (int i = tope; i >= 0; i--) {
            V[i].mostrar();
        }
    }

    public void vaciar() {
        while (!esVacia()) {
            eli();
        }
    }

    public int getTope() {
        return tope;
    }

    public void setTope(int tope) {
        this.tope = tope;
    }
}

