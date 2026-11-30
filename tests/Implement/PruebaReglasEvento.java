package Implement;

import java.time.LocalTime;

public final class PruebaReglasEvento {
    public static void main(String[] args) {
        testCamposNoVacios();
        testCapacidadNegativa();
        testTraslapeEstricto();
        System.out.println("Pruebas de reglas de eventos: OK");
    }

    private static void testCamposNoVacios() {
        assert ReglasEvento.camposCompletos("Conferencia", "2026-12-05");
        assert !ReglasEvento.camposCompletos("Conferencia", "  ");
    }

    private static void testCapacidadNegativa() {
        assert ReglasEvento.capacidadValida(100);
        assert !ReglasEvento.capacidadValida(-1);
    }

    private static void testTraslapeEstricto() {
        assert ReglasEvento.seTraslapan(
                LocalTime.of(9, 0), LocalTime.of(11, 0),
                LocalTime.of(10, 0), LocalTime.of(12, 0));
        assert ReglasEvento.horasValidas(LocalTime.of(9, 0), LocalTime.of(10, 0));
        assert !ReglasEvento.horasValidas(LocalTime.of(10, 0), LocalTime.of(10, 0));
        assert !ReglasEvento.horasValidas(LocalTime.of(11, 0), LocalTime.of(10, 0));
        assert !ReglasEvento.seTraslapan(
                LocalTime.of(9, 0), LocalTime.of(10, 0),
                LocalTime.of(10, 0), LocalTime.of(11, 0));
    }
}
