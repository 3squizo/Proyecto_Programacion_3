package Implement;


public class ColaSSoli extends ColaSoli {

    public ColaSSoli() {
        super();
    }

    public ColaSSoli(int MAX) {
        super(MAX);
    }

    public boolean esVacia() {
        return fi == fr;
    }

    public boolean esLlena() {
        return MAX > 0 && (fr + 1) % MAX == fi;
    }

    public int nroElem() {
        return (fr - fi + MAX) % MAX;
    }

    public boolean adi(Solicitud x) {
        if (esLlena() || x == null) return false;
        V[fr] = x;
        fr = (fr + 1) % MAX;
        return true;
    }

    public Solicitud eli() {
        if (esVacia()) {
            return null;
        }

        Solicitud x = V[fi];
        V[fi] = null;
        fi = (fi + 1) % MAX;

        return x;
    }

    public boolean llenar(java.util.List<Solicitud> solicitudes) {
        if (solicitudes == null) return false;
        for (Solicitud solicitud : solicitudes) {
            if (!adi(solicitud)) return false;
        }
        return true;
    }

    public void mostrar() {
        if (esVacia()) {
            System.out.println("Cola vacia");
            return;
        }

        int i = fi;

        while (i != fr) {
            V[i].mostrar();
            i = (i + 1) % MAX;
        }
    }

    public void vaciar() {
        while (!esVacia()) {
            eli();
        }
    }
}
