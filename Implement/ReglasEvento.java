package Implement;

import java.time.LocalTime;

public final class ReglasEvento {
    private ReglasEvento() {
    }

    public static boolean camposCompletos(String... valores) {
        if (valores == null || valores.length == 0) {
            return false;
        }
        for (String valor : valores) {
            if (valor == null || valor.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static boolean capacidadValida(int capacidad) {
        return capacidad >= 0;
    }

    public static boolean horasValidas(LocalTime inicio, LocalTime fin) {
        return inicio != null && fin != null && fin.isAfter(inicio);
    }

    public static boolean seTraslapan(LocalTime inicioA, LocalTime finA,
                                      LocalTime inicioB, LocalTime finB) {
        if (!horasValidas(inicioA, finA) || !horasValidas(inicioB, finB)) {
            return false;
        }
        return inicioA.isBefore(finB) && inicioB.isBefore(finA);
    }
}
