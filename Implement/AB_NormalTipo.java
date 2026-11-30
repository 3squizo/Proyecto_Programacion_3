package Implement;

import java.util.Scanner;

// Arbol binario normal (sin orden) de tipos de evento.
// Los nodos internos son grupos de tipos y las hojas son los tipos concretos
// que usa Evento.getTipo() (Academico, Comercial, Cultural, Deportivo).
public class AB_NormalTipo extends ArbolTipo {

    public AB_NormalTipo() {
        super();
    }

    public boolean esVacia() {
        return raiz == null;
    }

    // ---------- CREACION (igual que crear() de AB_Normal de la clase) ----------
    public void crear(NodoTipo R) {
        Scanner lee = new Scanner(System.in);
        if (R != null) {
            System.out.print("Nombre del tipo: ");
            R.getTipo().setNombre(lee.nextLine());
            System.out.print("tendra izq? s/n: ");
            if (lee.nextLine().equals("s")) {
                R.setIzq(new NodoTipo());
                crear(R.getIzq());
            }
            System.out.print("tendra der? s/n: ");
            if (lee.nextLine().equals("s")) {
                R.setDer(new NodoTipo());
                crear(R.getDer());
            }
        }
    }

    // ---------- RECORRIDOS ----------
    public void preorden(NodoTipo R) {
        if (R != null) {
            R.getTipo().mostrar();
            preorden(R.getIzq());
            preorden(R.getDer());
        }
    }

    public void inorden(NodoTipo R) {
        if (R != null) {
            inorden(R.getIzq());
            R.getTipo().mostrar();
            inorden(R.getDer());
        }
    }

    public void postorden(NodoTipo R) {
        if (R != null) {
            postorden(R.getIzq());
            postorden(R.getDer());
            R.getTipo().mostrar();
        }
    }

    // Por niveles sin usar cola: se muestra nivel por nivel de forma recursiva
    public void niveles(NodoTipo R) {
        int h = altura(R);
        for (int i = 1; i <= h; i++) {
            System.out.println("Nivel " + i + ":");
            mostrarNivel(R, i);
        }
    }

    private void mostrarNivel(NodoTipo R, int nivel) {
        if (R != null) {
            if (nivel == 1) {
                System.out.print("  ");
                R.getTipo().mostrar();
            } else {
                mostrarNivel(R.getIzq(), nivel - 1);
                mostrarNivel(R.getDer(), nivel - 1);
            }
        }
    }

    // ---------- CONSULTAS ----------
    public int nroNodos(NodoTipo R) {
        if (R == null) {
            return 0;
        }
        return 1 + nroNodos(R.getIzq()) + nroNodos(R.getDer());
    }

    public int altura(NodoTipo R) {
        if (R == null) {
            return 0;
        }
        return 1 + Math.max(altura(R.getIzq()), altura(R.getDer()));
    }

    public boolean esHoja(NodoTipo R) {
        return R != null && R.getIzq() == null && R.getDer() == null;
    }

    public void hojas(NodoTipo R) {
        if (R != null) {
            if (esHoja(R)) {
                R.getTipo().mostrar();
            }
            hojas(R.getIzq());
            hojas(R.getDer());
        }
    }

    public int nroHojas(NodoTipo R) {
        if (R == null) {
            return 0;
        }
        if (esHoja(R)) {
            return 1;
        }
        return nroHojas(R.getIzq()) + nroHojas(R.getDer());
    }

    // Busca un tipo por nombre. Devuelve el nodo o null si no existe
    public NodoTipo buscar(NodoTipo R, String nombre) {
        if (R == null) {
            return null;
        }
        if (R.getTipo().getNombre().equalsIgnoreCase(nombre)) {
            return R;
        }
        NodoTipo enIzq = buscar(R.getIzq(), nombre);
        if (enIzq != null) {
            return enIzq;
        }
        return buscar(R.getDer(), nombre);
    }

    // Total de eventos de un nodo y de todos sus descendientes
    // (para un grupo, es la suma de los tipos que contiene)
    public int nroEventos(NodoTipo R) {
        if (R == null) {
            return 0;
        }
        return R.getTipo().getLE().nroNodos() + nroEventos(R.getIzq()) + nroEventos(R.getDer());
    }

    // ---------- CLASIFICACION POR TIPO ----------
    // Agrega el evento a la lista de su tipo (se guarda la misma referencia
    // que esta en la lista de programados, no se copia)
    public boolean clasificar(Evento e) {
        NodoTipo n = buscar(raiz, e.getTipo());
        if (n == null || !esHoja(n)) {
            System.out.println("Tipo no registrado para el evento " + e.getId() + ": " + e.getTipo());
            return false;
        }
        n.getTipo().getLE().adiFinal(e);
        return true;
    }

    // Clasifica todos los eventos de una lista doble (ej. programados)
    public void clasificarLista(LD_NormalEvent lista) {
        NodoEvent aux = lista.getE();
        while (aux != null) {
            clasificar(aux.getEv());
            aux = aux.getSig();
        }
    }

    // Muestra el arbol en preorden con sangria; cada hoja lista sus eventos
    public void mostrarPorTipo(NodoTipo R, int nivel) {
        if (R != null) {
            String sangria = "";
            for (int i = 0; i < nivel; i++) {
                sangria += "    ";
            }
            if (esHoja(R)) {
                System.out.println(sangria + R.getTipo().getNombre() + " (" + R.getTipo().getLE().nroNodos() + " eventos)");
                NodoEvent aux = R.getTipo().getLE().getE();
                while (aux != null) {
                    Evento e = aux.getEv();
                    System.out.println(sangria + "    - [" + e.getId() + "] " + e.getNombre() + " (" + e.getEstado() + ")");
                    aux = aux.getSig();
                }
            } else {
                System.out.println(sangria + R.getTipo().getNombre() + " [grupo: " + nroEventos(R) + " eventos]");
            }
            mostrarPorTipo(R.getIzq(), nivel + 1);
            mostrarPorTipo(R.getDer(), nivel + 1);
        }
    }

    public void mostrar() {
        if (esVacia()) {
            System.out.println("No existen tipos registrados");
            return;
        }
        mostrarPorTipo(raiz, 0);
    }
}
